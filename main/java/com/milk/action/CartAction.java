package com.milk.action;

import com.milk.dao.ProductDao;
import com.milk.entity.CartItem;
import com.milk.entity.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Iterator;
import java.util.List;

/**
 * 购物车：基于 Session 保存，无需登录即可加购，提交订单时再校验登录。
 */
public class CartAction extends BaseAction {

    private static final long serialVersionUID = 1L;

    private final ProductDao productDao = new ProductDao();

    private int productId;
    private int qty = 1;

    /** 结算页展示用 */
    private BigDecimal total = BigDecimal.ZERO;
    private int estimatedPoints;

    public String view() {
        List<CartItem> cart = cart();
        BigDecimal sum = BigDecimal.ZERO;
        for (CartItem item : cart) {
            sum = sum.add(item.getSubtotal());
        }
        total = sum;
        estimatedPoints = sum.setScale(0, RoundingMode.DOWN).intValue();
        return SUCCESS;
    }

    /** 加入购物车 */
    public String add() {
        Product product = productDao.findById(productId);
        if (product == null || product.getStatus() != 1) {
            setFlash("该饮品暂时无法购买，换一杯试试");
            return "home";
        }
        int addQty = qty <= 0 ? 1 : qty;
        List<CartItem> cart = cart();
        for (CartItem item : cart) {
            if (item.getProductId() == productId) {
                item.setQty(item.getQty() + addQty);
                setFlash("「" + product.getName() + "」已加购");
                return "cart";
            }
        }
        cart.add(new CartItem(product, addQty));
        setFlash("「" + product.getName() + "」已放入杯袋");
        return "cart";
    }

    /** 修改数量，数量 <= 0 时移除 */
    public String update() {
        List<CartItem> cart = cart();
        Iterator<CartItem> iterator = cart.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getProductId() == productId) {
                if (qty <= 0) {
                    iterator.remove();
                } else {
                    item.setQty(Math.min(qty, 99));
                }
                break;
            }
        }
        return SUCCESS;
    }

    public String remove() {
        List<CartItem> cart = cart();
        Iterator<CartItem> iterator = cart.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getProductId() == productId) {
                iterator.remove();
                break;
            }
        }
        return SUCCESS;
    }

    public String clear() {
        cart().clear();
        return SUCCESS;
    }

    // ==================== getter / setter ====================

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public int getEstimatedPoints() {
        return estimatedPoints;
    }
}
