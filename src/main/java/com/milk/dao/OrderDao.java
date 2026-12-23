package com.milk.dao;

import com.milk.entity.CartItem;
import com.milk.entity.Order;
import com.milk.entity.OrderItem;
import com.milk.entity.Product;
import com.milk.util.DBUtil;
import com.milk.util.RowMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单数据访问，下单 / 积分兑换涉及多表写入，统一使用事务保证一致性。
 */
public class OrderDao {

    private static final RowMapper<Order> ORDER_MAPPER = new RowMapper<Order>() {
        @Override
        public Order map(ResultSet rs) throws SQLException {
            Order o = new Order();
            o.setId(rs.getInt("id"));
            o.setOrderNo(rs.getString("order_no"));
            o.setUserId(rs.getInt("user_id"));
            o.setUsername(rs.getString("username"));
            o.setTotalAmount(rs.getBigDecimal("total_amount"));
            o.setPayType(rs.getString("pay_type"));
            o.setPointsEarn(rs.getInt("points_earn"));
            o.setPointsCost(rs.getInt("points_cost"));
            o.setStatus(rs.getInt("status"));
            o.setRemark(rs.getString("remark"));
            o.setCreateTime(DBUtil.toDate(rs, "create_time"));
            return o;
        }
    };

    private static final RowMapper<OrderItem> ITEM_MAPPER = new RowMapper<OrderItem>() {
        @Override
        public OrderItem map(ResultSet rs) throws SQLException {
            OrderItem item = new OrderItem();
            item.setId(rs.getInt("id"));
            item.setOrderId(rs.getInt("order_id"));
            item.setProductId(rs.getInt("product_id"));
            item.setProductName(rs.getString("product_name"));
            item.setPrice(rs.getBigDecimal("price"));
            item.setQty(rs.getInt("qty"));
            return item;
        }
    };

    private static final String SELECT_ORDER =
            "select o.*, u.username from t_order o left join t_user u on u.id = o.user_id ";

    // ==================== 查询 ====================

    /** 某会员的历史订单 */
    public List<Order> listByUser(int userId) {
        return DBUtil.query(SELECT_ORDER + "where o.user_id = ? order by o.id desc", ORDER_MAPPER, userId);
    }

    /** 后台订单列表，status 为 null 表示全部 */
    public List<Order> listAll(Integer status) {
        if (status == null) {
            return DBUtil.query(SELECT_ORDER + "order by o.id desc", ORDER_MAPPER);
        }
        return DBUtil.query(SELECT_ORDER + "where o.status = ? order by o.id desc", ORDER_MAPPER, status);
    }

    public Order findById(int id) {
        return DBUtil.queryOne(SELECT_ORDER + "where o.id = ?", ORDER_MAPPER, id);
    }

    public List<OrderItem> findItems(int orderId) {
        return DBUtil.query("select * from t_order_item where order_id = ? order by id", ITEM_MAPPER, orderId);
    }

    /** 给订单列表填充明细 */
    public void fillItems(List<Order> orders) {
        for (Order order : orders) {
            order.setItems(findItems(order.getId()));
        }
    }

    public long countAll() {
        return DBUtil.queryCount("select count(*) from t_order");
    }

    // ==================== 业务写入 ====================

    /**
     * 正常下单：写订单 + 明细 + 赠送积分 + 积分流水 + 累加销量，全部在一个事务中完成。
     *
     * @return 已带有 id / orderNo / pointsEarn 的订单对象
     */
    public Order createCashOrder(int userId, List<CartItem> items, String remark) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }
        int earn = total.setScale(0, RoundingMode.DOWN).intValue(); // 1 元 = 1 积分

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setPayType(Order.PAY_CASH);
        order.setPointsEarn(earn);
        order.setStatus(Order.STATUS_WAITING);
        order.setRemark(remark);

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            int orderId = insertOrder(conn, order);
            insertItems(conn, orderId, items);
            addUserPoints(conn, userId, earn);
            insertPointsRecord(conn, userId, earn, "ORDER",
                    "下单赠送积分（订单号 " + order.getOrderNo() + "）", orderId);
            addProductSales(conn, items);

            conn.commit();
            order.setId(orderId);
            return order;
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw new RuntimeException("下单失败：" + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * 积分兑换：扣积分 + 生成一笔 0 元兑换订单。
     *
     * @return true 兑换成功；false 积分不足
     */
    public boolean createPointsOrder(int userId, Product product, int cost) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "update t_user set points = points - ? where id = ? and points >= ?")) {
                ps.setInt(1, cost);
                ps.setInt(2, userId);
                ps.setInt(3, cost);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            Order order = new Order();
            order.setOrderNo(generateOrderNo());
            order.setUserId(userId);
            order.setTotalAmount(BigDecimal.ZERO);
            order.setPayType(Order.PAY_POINTS);
            order.setPointsCost(cost);
            order.setStatus(Order.STATUS_WAITING);
            order.setRemark("积分兑换：" + product.getName());

            int orderId = insertOrder(conn, order);

            List<CartItem> items = new ArrayList<CartItem>();
            CartItem item = new CartItem();
            item.setProductId(product.getId());
            item.setName(product.getName());
            item.setPrice(BigDecimal.ZERO);
            item.setQty(1);
            item.setCoverClass(product.getCoverClass());
            items.add(item);
            insertItems(conn, orderId, items);

            insertPointsRecord(conn, userId, -cost, "EXCHANGE", "积分兑换「" + product.getName() + "」", orderId);

            conn.commit();
            return true;
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw new RuntimeException("积分兑换失败：" + e.getMessage(), e);
        } finally {
            closeQuietly(conn);
        }
    }

    /** 管理员修改订单状态 */
    public int updateStatus(int orderId, int status) {
        return DBUtil.update("update t_order set status = ? where id = ?", status, orderId);
    }

    /** 会员取消订单：只能取消自己的、待接单的订单 */
    public int cancelByUser(int orderId, int userId) {
        return DBUtil.update("update t_order set status = ? where id = ? and user_id = ? and status = ?",
                Order.STATUS_CANCELED, orderId, userId, Order.STATUS_WAITING);
    }

    // ==================== 内部工具方法 ====================

    private int insertOrder(Connection conn, Order order) throws SQLException {
        String sql = "insert into t_order(order_no, user_id, total_amount, pay_type, points_earn, points_cost, status, remark) "
                + "values(?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getOrderNo());
            ps.setInt(2, order.getUserId());
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setString(4, order.getPayType());
            ps.setInt(5, order.getPointsEarn());
            ps.setInt(6, order.getPointsCost());
            ps.setInt(7, order.getStatus());
            ps.setString(8, order.getRemark());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void insertItems(Connection conn, int orderId, List<CartItem> items) throws SQLException {
        String sql = "insert into t_order_item(order_id, product_id, product_name, price, qty) values(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (CartItem item : items) {
                ps.setInt(1, orderId);
                ps.setInt(2, item.getProductId());
                ps.setString(3, item.getName());
                ps.setBigDecimal(4, item.getPrice());
                ps.setInt(5, item.getQty());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void addUserPoints(Connection conn, int userId, int points) throws SQLException {
        if (points <= 0) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "update t_user set points = points + ? where id = ?")) {
            ps.setInt(1, points);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private void insertPointsRecord(Connection conn, int userId, int points, String type,
                                    String remark, int orderId) throws SQLException {
        String sql = "insert into t_points_record(user_id, points, type, remark, order_id) values(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, points);
            ps.setString(3, type);
            ps.setString(4, remark);
            ps.setInt(5, orderId);
            ps.executeUpdate();
        }
    }

    private void addProductSales(Connection conn, List<CartItem> items) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "update t_product set sales = sales + ? where id = ?")) {
            for (CartItem item : items) {
                ps.setInt(1, item.getQty());
                ps.setInt(2, item.getProductId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // 忽略回滚异常
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
                // 忽略
            }
            DBUtil.close(conn);
        }
    }

    /** 订单号：MT + 年月日时分秒 + 3 位随机数 */
    private String generateOrderNo() {
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int random = ThreadLocalRandom.current().nextInt(100, 1000);
        return "MT" + time + random;
    }
}
