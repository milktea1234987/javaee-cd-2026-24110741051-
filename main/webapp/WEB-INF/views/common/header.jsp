<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<header class="site-header">
    <div class="wrap header-inner">
        <a class="brand" href="${ctx}/index.action">
            <span class="brand-seal">茶</span>
            <span class="brand-text"><b>茶隐</b><i>CHAYIN TEA</i></span>
        </a>

        <nav class="nav">
            <a href="${ctx}/index.action" class="${active eq 'home' ? 'on' : ''}">点单</a>
            <a href="${ctx}/points.action" class="${active eq 'points' ? 'on' : ''}">积分商城</a>
            <a href="${ctx}/orders.action" class="${active eq 'orders' ? 'on' : ''}">我的订单</a>
            <c:if test="${sessionScope.user.role eq 1}">
                <a href="${ctx}/adminProducts.action">管理后台</a>
            </c:if>
        </nav>

        <div class="header-right">
            <c:if test="${not empty sessionScope.user}">
                <span class="header-points">积分 <b>${sessionScope.user.points}</b></span>
            </c:if>
            <a class="cart-link" href="${ctx}/cart.action">
                杯袋<span class="cart-badge">${fn:length(sessionScope.cart)}</span>
            </a>
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <span class="header-user">${fn:escapeXml(sessionScope.user.username)}</span>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/logout.action">退出</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-primary btn-sm" href="${ctx}/login.action">登录 / 注册</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>

<jsp:include page="/WEB-INF/views/common/toast.jsp"/>
