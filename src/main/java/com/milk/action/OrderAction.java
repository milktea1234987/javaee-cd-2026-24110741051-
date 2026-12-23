package com.milk.action;

import com.milk.dao.OrderDao;
import com.milk.entity.CartItem;
import com.milk.entity.Order;
import com.milk.entity.User;

import java.util.List;

/**
 * 订单：会员下单、历史订单、取消；管理员查看与流转状态。
 */
public class OrderAction extends BaseAction {

    private static final long serialVersionUID = 1L;

    private final OrderDao orderDao = new OrderDao();

    private Integer id;
    private Integer status;
    private String remark;

    private List<Order> orders;
    private Order order;

    /** 提交订单 */
    public String submit() {
        User user = currentUser();
        List<CartItem> cart = cart();
        if (cart.isEmpty()) {
            setFlash("杯袋还是空的，先去挑一杯吧");
            return "cartPage";
        }
        Order created = orderDao.createCashOrder(user.getId(), cart, remark);
        cart.clear();
        refreshUser();
        setFlash("下单成功！本单获得 " + created.getPointsEarn() + " 积分，可在积分商城兑换好茶");
        return SUCCESS;
    }

    /** 我的订单 */
    public String list() {
        orders = orderDao.listByUser(currentUser().getId());
        orderDao.fillItems(orders);
        return SUCCESS;
    }

    /** 取消订单（仅待接单） */
    public String cancel() {
        if (id == null) {
            return SUCCESS;
        }
        int rows = orderDao.cancelByUser(id, currentUser().getId());
        setFlash(rows > 0 ? "订单已取消" : "当前订单状态不可取消");
        return SUCCESS;
    }

    // ==================== 管理员：订单管理 ====================

    public String adminList() {
        orders = orderDao.listAll(status);
        orderDao.fillItems(orders);
        return SUCCESS;
    }

    /** 后台推进订单状态：0 待接单 -> 1 制作中 -> 2 已完成；3 为取消 */
    public String adminStatus() {
        if (id == null || status == null) {
            setFlash("参数不完整");
            return SUCCESS;
        }
        orderDao.updateStatus(id, status);
        setFlash("订单状态已更新为「" + statusText(status) + "」");
        return SUCCESS;
    }

    private String statusText(int value) {
        switch (value) {
            case 0:
                return "待接单";
            case 1:
                return "制作中";
            case 2:
                return "已完成";
            case 3:
                return "已取消";
            default:
                return "未知";
        }
    }

    // ==================== getter / setter ====================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public Order getOrder() {
        return order;
    }
}
