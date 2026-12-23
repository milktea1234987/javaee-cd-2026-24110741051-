package com.milk.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 饮品
 */
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 积分兑换比例：1 元 = 10 积分 */
    public static final int POINTS_RATE = 10;

    private int id;
    private String name;
    /** 鲜奶茶 / 果茶 / 纯茶 */
    private String category;
    private BigDecimal price;
    private String description;
    private String image;
    /** 1-上架 0-下架 */
    private int status;
    private int sales;
    private Date createTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price == null ? BigDecimal.ZERO : price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getSales() {
        return sales;
    }

    public void setSales(int sales) {
        this.sales = sales;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /** 积分兑换所需积分，如 18.00 元 -> 180 积分 */
    public BigDecimal getPointsPrice() {
        return getPrice().multiply(new BigDecimal(POINTS_RATE)).setScale(0, RoundingMode.CEILING);
    }

    /** 封面样式类，用于 JSP 中区分茶系配色 */
    public String getCoverClass() {
        if ("果茶".equals(category)) {
            return "cover-fruit";
        }
        if ("纯茶".equals(category)) {
            return "cover-pure";
        }
        return "cover-milk";
    }

    public String getStatusText() {
        return status == 1 ? "在售" : "已下架";
    }
}
