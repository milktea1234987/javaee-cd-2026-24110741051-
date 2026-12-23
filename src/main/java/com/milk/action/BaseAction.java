package com.milk.action;

import com.milk.dao.UserDao;
import com.milk.entity.CartItem;
import com.milk.entity.User;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.interceptor.SessionAware;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Action 基类：统一处理 Session、当前登录用户、购物车与提示消息。
 */
public abstract class BaseAction extends ActionSupport implements SessionAware {

    private static final long serialVersionUID = 1L;

    /** 购物车在 Session 中的 key */
    public static final String SESSION_CART = "cart";
    /** 提示消息在 Session 中的 key */
    public static final String SESSION_FLASH = "flash";

    protected Map<String, Object> session;

    @Override
    public void setSession(Map<String, Object> session) {
        this.session = session;
    }

    /** 当前登录用户，未登录返回 null */
    protected User currentUser() {
        Object value = session.get("user");
        return value instanceof User ? (User) value : null;
    }

    protected boolean isAdmin() {
        User user = currentUser();
        return user != null && user.getRole() == User.ROLE_ADMIN;
    }

    /** 从数据库重新加载当前用户，保证页面上的积分是最新的 */
    protected void refreshUser() {
        User user = currentUser();
        if (user == null) {
            return;
        }
        User fresh = new UserDao().findById(user.getId());
        if (fresh != null) {
            session.put("user", fresh);
        }
    }

    /** 购物车，不存在时创建 */
    @SuppressWarnings("unchecked")
    protected List<CartItem> cart() {
        Object value = session.get(SESSION_CART);
        if (value instanceof List) {
            return (List<CartItem>) value;
        }
        List<CartItem> cart = new ArrayList<CartItem>();
        session.put(SESSION_CART, cart);
        return cart;
    }

    /** 写入一次性提示消息，页面展示后自动清除 */
    protected void setFlash(String message) {
        session.put(SESSION_FLASH, message);
    }
}
