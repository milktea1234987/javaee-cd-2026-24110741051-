package com.milk.entity;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 购物车条目（保存在 Session 中）
 */
public class CartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productId;
    private String name;
    private BigDecimal price;
    private int qty;
    /** 封面样式类，随商品一起缓存 */
    private String coverClass = "cover-milk";

    public CartItem() {
    }

    public CartItem(Product product, int qty) {
        this.productId = product.getId();
        this.name = product.getName();
        this.price = product.getPrice();
        this.qty = qty;
        this.coverClass = product.getCoverClass();
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price == null ? BigDecimal.ZERO : price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public String getCoverClass() {
        return coverClass;
    }

    public void setCoverClass(String coverClass) {
        this.coverClass = coverClass;
    }

    /** 小计 = 单价 * 数量 */
    public BigDecimal getSubtotal() {
        return getPrice().multiply(new BigDecimal(qty));
    }
}
