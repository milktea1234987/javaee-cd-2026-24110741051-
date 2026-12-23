<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="points" scope="request"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>积分商城 · 茶隐 CHAYIN</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="wrap">
    <div class="page-head">
        <h1>积分商城</h1>
        <p>下单即得积分，积分可直接兑换一杯好茶</p>
    </div>

    <div class="points-hero">
        <div class="points-card">
            <span>MY POINTS · 可用积分</span>
            <b>${sessionScope.user.points}</b>
            <p>每消费 1 元累积 1 积分</p>
        </div>
        <div class="points-rule">
            <h4>积分规则</h4>
            1. 下单成功后按订单金额赠送积分（1 元 = 1 积分）；<br>
            2. 兑换所需积分 = 饮品售价 × 10，兑换后生成 0 元订单；<br>
            3. 兑换订单同样到店出示订单号取茶，积分不足时无法兑换。
        </div>
    </div>

    <div class="section-head" style="margin-top:8px;">
        <h2 style="font-size:24px;">可兑换茶单</h2>
        <p>选择一杯，用积分换取今日份的闲适</p>
    </div>

    <div class="exchange-grid">
        <c:forEach var="p" items="${products}">
            <div class="exchange-card">
                <div class="cover ${p.coverClass}" style="height:112px;border-radius:12px;">
                    <span class="cover-char">${fn:substring(p.name, 0, 1)}</span>
                </div>
                <div class="name">${p.name}</div>
                <div class="muted">${p.category}</div>
                <div class="cost">${p.pointsPrice} 积分 / 杯</div>
                <form action="${ctx}/pointsExchange.action" method="post">
                    <input type="hidden" name="productId" value="${p.id}">
                    <button class="btn btn-gold btn-sm btn-block" type="submit"
                            onclick="return confirm('确认用 ${p.pointsPrice} 积分兑换「${p.name}」吗？');">立即兑换</button>
                </form>
            </div>
        </c:forEach>
    </div>

    <div class="section-head" style="margin-top:54px;">
        <h2 style="font-size:24px;">积分明细</h2>
        <p>最近 50 条记录</p>
    </div>

    <c:choose>
        <c:when test="${empty records}">
            <div class="empty">
                <p class="empty-mark">零</p>
                <h3>积分明细还是空的</h3>
                <p>下单或兑换后，这里会记录每一笔积分变动</p>
                <a class="btn btn-primary" href="${ctx}/index.action">去点单赚积分</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="record-list">
                <c:forEach var="r" items="${records}" varStatus="st">
                    <c:if test="${st.index < 50}">
                        <div class="record-row">
                            <span class="record-type">${r.typeText}</span>
                            <div>
                                <div>${r.remark}</div>
                                <div class="muted"><fmt:formatDate value="${r.createTime}" pattern="yyyy-MM-dd HH:mm"/></div>
                            </div>
                            <span class="${r.points > 0 ? 'plus' : 'minus'}">${r.pointsText}</span>
                        </div>
                    </c:if>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<div style="height:60px;"></div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
