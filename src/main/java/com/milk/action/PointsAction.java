package com.milk.action;

import com.milk.dao.OrderDao;
import com.milk.dao.PointsDao;
import com.milk.dao.ProductDao;
import com.milk.entity.PointsRecord;
import com.milk.entity.Product;
import com.milk.entity.User;

import java.util.List;

/**
 * 积分商城：展示可兑换饮品与积分流水，处理兑换。
 */
public class PointsAction extends BaseAction {

    private static final long serialVersionUID = 1L;

    private final ProductDao productDao = new ProductDao();
    private final PointsDao pointsDao = new PointsDao();
    private final OrderDao orderDao = new OrderDao();

    private Integer productId;
    private List<Product> products;
    private List<PointsRecord> records;

    public String index() {
        refreshUser();
        User user = currentUser();
        products = productDao.listOnSale(null);
        records = pointsDao.listByUser(user.getId());
        return SUCCESS;
    }

    /** 积分兑换一杯饮品 */
    public String exchange() {
        User user = currentUser();
        if (productId == null) {
            setFlash("请选择要兑换的饮品");
            return SUCCESS;
        }
        Product product = productDao.findById(productId);
        if (product == null || product.getStatus() != 1) {
            setFlash("该饮品暂不可兑换");
            return SUCCESS;
        }
        int cost = product.getPointsPrice().intValue();
        boolean success = orderDao.createPointsOrder(user.getId(), product, cost);
        if (success) {
            refreshUser();
            setFlash("兑换成功！「" + product.getName() + "」已进入订单，请到店取茶");
        } else {
            setFlash("积分不足，还需 " + (cost - user.getPoints()) + " 积分");
        }
        return SUCCESS;
    }

    // ==================== getter / setter ====================

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public List<Product> getProducts() {
        return products;
    }

    public List<PointsRecord> getRecords() {
        return records;
    }
}
