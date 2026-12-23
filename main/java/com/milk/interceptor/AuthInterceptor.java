package com.milk.interceptor;

import com.milk.entity.User;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;

import java.util.Map;

/**
 * 登录 / 权限拦截器。
 * <ul>
 *     <li>role 不配置（-1）：只校验是否登录</li>
 *     <li>role=1：额外校验必须是管理员</li>
 * </ul>
 * 返回 "login" 由全局结果跳转登录页，返回 "forbidden" 跳回首页。
 */
public class AuthInterceptor extends AbstractInterceptor {

    private static final long serialVersionUID = 1L;

    private int role = -1;

    public void setRole(int role) {
        this.role = role;
    }

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();
        Object value = session.get("user");
        if (value == null) {
            return "login";
        }
        User user = (User) value;
        if (user.getStatus() == 0) {
            session.remove("user");
            return "login";
        }
        if (role > 0 && user.getRole() != role) {
            return "forbidden";
        }
        return invocation.invoke();
    }
}
