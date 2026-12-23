<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="orders" scope="request"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>我的订单 · 茶隐 CHAYIN</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="wrap">
    <div class="page-head">
        <h1>我的订单</h1>
        <p>共 ${fn:length(orders)} 笔订单，可在待接单时取消</p>
    </div>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty">
                <p class="empty-mark">初</p>
                <h3>还没有下过单</h3>
                <p>今日茶单已备好，去挑一杯吧</p>
                <a class="btn btn-primary" href="${ctx}/index.action">去点单</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="order-list">
                <c:forEach var="o" items="${orders}">
                    <article class="order-card">
                        <div class="order-head">
                            <span class="order-no">订单号 ${o.orderNo}</span>
                            <span><fmt:formatDate value="${o.createTime}" pattern="yyyy-MM-dd HH:mm"/></span>
                            <c:if test="${o.pointsOrder}">
                                <span class="badge badge--points">积分兑换</span>
                            </c:if>
                            <span class="spacer"></span>
                            <span class="badge ${o.statusClass}">${o.statusText}</span>
                        </div>

                        <div class="order-body">
                            <div class="order-items">
                                <c:forEach var="item" items="${o.items}">
                                    <div class="order-item">
                                        <div class="cart-cover cover-milk">
                                            <span class="cover-char">${fn:substring(item.productName, 0, 1)}</span>
                                        </div>
                                        <div class="order-item-name">
                                                ${item.productName}
                                            <span class="order-item-qty">× ${item.qty}</span>
                                        </div>
                                        <div class="order-item-price">¥${item.price}</div>
                                    </div>
                                </c:forEach>
                                <c:if test="${not empty o.remark}">
                                    <p class="order-remark">备注：${o.remark}</p>
                                </c:if>
                            </div>

                            <div class="order-side">
                                <div><span>合计金额</span> <b class="total">¥${o.totalAmount}</b></div>
                                <div>共 ${o.cupCount} 杯</div>
                                <c:if test="${o.pointsEarn > 0}">
                                    <div>获得积分 +${o.pointsEarn}</div>
                                </c:if>
                                <c:if test="${o.pointsCost > 0}">
                                    <div>消耗积分 -${o.pointsCost}</div>
                                </c:if>
                                <div class="actions">
                                    <c:if test="${o.cancelable}">
                                        <a class="btn btn-ghost btn-sm" href="${ctx}/orderCancel.action?id=${o.id}"
                                           onclick="return confirm('确认取消这笔订单吗？');">取消订单</a>
                                    </c:if>
                                    <a class="btn btn-primary btn-sm" href="${ctx}/index.action">再来一杯</a>
                                </div>
                            </div>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
