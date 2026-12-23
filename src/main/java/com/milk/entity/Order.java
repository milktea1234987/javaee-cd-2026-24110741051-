package com.milk.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 订单
 */
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int STATUS_WAITING = 0;
    public static final int STATUS_MAKING = 1;
    public static final int STATUS_DONE = 2;
    public static final int STATUS_CANCELED = 3;

    public static final String PAY_CASH = "CASH";
    public static final String PAY_POINTS = "POINTS";

    private int id;
    private String orderNo;
    private int userId;
    /** 关联查询出的会员名 */
    private String username;
    private BigDecimal totalAmount;
    private String payType;
    private int pointsEarn;
    private int pointsCost;
    private int status;
    private String remark;
    private Date createTime;
    private List<OrderItem> items = new ArrayList<OrderItem>();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount == null ? BigDecimal.ZERO : totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPayType() {
        return payType;
    }

    public void setPayType(String payType) {
        this.payType = payType;
    }

    public int getPointsEarn() {
        return pointsEarn;
    }

    public void setPointsEarn(int pointsEarn) {
        this.pointsEarn = pointsEarn;
    }

    public int getPointsCost() {
        return pointsCost;
    }

    public void setPointsCost(int pointsCost) {
        this.pointsCost = pointsCost;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public String getStatusText() {
        switch (status) {
            case STATUS_WAITING:
                return "待接单";
            case STATUS_MAKING:
                return "制作中";
            case STATUS_DONE:
                return "已完成";
            case STATUS_CANCELED:
                return "已取消";
            default:
                return "未知状态";
        }
    }

    /** 状态样式类，对应 style.css 中的 .badge--xxx */
    public String getStatusClass() {
        switch (status) {
            case STATUS_WAITING:
                return "badge--waiting";
            case STATUS_MAKING:
                return "badge--making";
            case STATUS_DONE:
                return "badge--done";
            default:
                return "badge--cancel";
        }
    }

    public boolean isPointsOrder() {
        return PAY_POINTS.equals(payType);
    }

    /** 会员可取消：仅待接单状态 */
    public boolean isCancelable() {
        return status == STATUS_WAITING;
    }

    /** 订单内饮品总杯数 */
    public int getCupCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQty();
        }
        return count;
    }
}
