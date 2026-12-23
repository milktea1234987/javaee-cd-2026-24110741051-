<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<aside class="sidebar">
    <a class="brand" href="${ctx}/index.action">
        <span class="brand-seal">茶</span>
        <span class="brand-text"><b>茶隐</b><i>ADMIN CONSOLE</i></span>
    </a>

    <nav class="side-nav">
        <a href="${ctx}/adminProducts.action" class="${active eq 'products' ? 'on' : ''}">饮品管理</a>
        <a href="${ctx}/adminMembers.action" class="${active eq 'members' ? 'on' : ''}">会员管理</a>
        <a href="${ctx}/adminOrders.action" class="${active eq 'orders' ? 'on' : ''}">订单管理</a>
    </nav>

    <div class="side-foot">
        <p>${sessionScope.user.username}</p>
        <a href="${ctx}/index.action">返回前台</a>
        <a href="${ctx}/logout.action">退出登录</a>
    </div>
</aside>

<jsp:include page="/WEB-INF/views/common/toast.jsp"/>
