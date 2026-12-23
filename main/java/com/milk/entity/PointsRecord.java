package com.milk.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 积分流水
 */
public class PointsRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    /** 正数加分，负数扣分 */
    private int points;
    /** ORDER / EXCHANGE / ADJUST */
    private String type;
    private String remark;
    private Integer orderId;
    private Date createTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getTypeText() {
        if ("ORDER".equals(type)) {
            return "下单赠送";
        }
        if ("EXCHANGE".equals(type)) {
            return "积分兑换";
        }
        if ("ADJUST".equals(type)) {
            return "门店调整";
        }
        return "积分变动";
    }

    /** 展示用：+12 / -180 */
    public String getPointsText() {
        return (points > 0 ? "+" : "") + points;
    }
}
