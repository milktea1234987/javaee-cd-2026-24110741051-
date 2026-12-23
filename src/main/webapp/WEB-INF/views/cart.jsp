<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="cart" scope="request"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>我的杯袋 · 茶隐 CHAYIN</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="wrap">
    <div class="page-head">
        <h1>我的杯袋</h1>
        <p>确认茶饮与数量后提交订单，到店出示订单号即可取茶</p>
    </div>

    <c:choose>
        <c:when test="${empty sessionScope.cart}">
            <div class="empty">
                <p class="empty-mark">空</p>
                <h3>杯袋里还没有茶</h3>
                <p>去茶单挑一杯，今日份的闲适值得</p>
                <a class="btn btn-primary" href="${ctx}/index.action">去点单</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="cart-layout">
                <div class="cart-list">
                    <c:forEach var="item" items="${sessionScope.cart}">
                        <div class="cart-row">
                            <div class="cart-cover ${item.coverClass}">
                                <span class="cover-char">${fn:substring(item.name, 0, 1)}</span>
                            </div>
                            <div class="cart-info">
                                <h4>${item.name}</h4>
                                <p class="muted">单价 ¥${item.price}</p>
                            </div>
                            <form class="qty-form" action="${ctx}/cartUpdate.action" method="post">
                                <input type="hidden" name="productId" value="${item.productId}">
                                <button class="qty-btn" type="submit" name="qty" value="${item.qty - 1}">−</button>
                                <span class="qty-num">${item.qty}</span>
                                <button class="qty-btn" type="submit" name="qty" value="${item.qty + 1}">+</button>
                            </form>
                            <div class="cart-price">¥${item.subtotal}</div>
                            <a class="link-muted" href="${ctx}/cartRemove.action?productId=${item.productId}">移除</a>
                        </div>
                    </c:forEach>
                </div>

                <aside class="summary">
                    <h3>结算</h3>
                    <div class="summary-row">
                        <span>茶饮件数</span>
                        <b>${fn:length(sessionScope.cart)} 件</b>
                    </div>
                    <div class="summary-row">
                        <span>合计金额</span>
                        <b class="total">¥${total}</b>
                    </div>
                    <p class="summary-tip">本单预计获得 <b>${estimatedPoints}</b> 积分（1 元 = 1 积分），可用于积分商城兑换好茶。</p>

                    <form action="${ctx}/orderSubmit.action" method="post">
                        <label class="field">
                            <span>备注（选填）</span>
                            <input type="text" name="remark" maxlength="100" placeholder="如：少冰 / 不另外加糖 / 打包">
                        </label>
                        <button class="btn btn-primary btn-block" type="submit">提交订单</button>
                    </form>

                    <div class="auth-foot">
                        <a href="${ctx}/cartClear.action">清空杯袋</a>
                        <a href="${ctx}/index.action">继续点单</a>
                    </div>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
