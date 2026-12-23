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
    <title>订单管理 · 茶隐后台</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="admin-shell">
    <jsp:include page="/WEB-INF/views/admin/_nav.jsp"/>

    <main class="admin-main">
        <div class="admin-top">
            <div>
                <h1>订单管理</h1>
                <p>共 ${fn:length(orders)} 笔订单，按「待接单 → 制作中 → 已完成」流转</p>
            </div>
        </div>

        <div class="tabs">
            <a class="tab ${empty status ? 'on' : ''}" href="${ctx}/adminOrders.action">全部</a>
            <a class="tab ${status eq 0 ? 'on' : ''}" href="${ctx}/adminOrders.action?status=0">待接单</a>
            <a class="tab ${status eq 1 ? 'on' : ''}" href="${ctx}/adminOrders.action?status=1">制作中</a>
            <a class="tab ${status eq 2 ? 'on' : ''}" href="${ctx}/adminOrders.action?status=2">已完成</a>
            <a class="tab ${status eq 3 ? 'on' : ''}" href="${ctx}/adminOrders.action?status=3">已取消</a>
        </div>

        <div class="panel">
            <div class="panel-head">
                <h2>订单列表</h2>
                <span class="spacer"></span>
                <span class="muted">积分兑换订单金额为 0</span>
            </div>

            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>订单号</th>
                        <th>会员</th>
                        <th>饮品内容</th>
                        <th>金额</th>
                        <th>积分</th>
                        <th>下单时间</th>
                        <th>状态</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="o" items="${orders}">
                        <tr>
                            <td>
                                <div>${o.orderNo}</div>
                                <c:if test="${o.pointsOrder}">
                                    <span class="badge badge--points">积分兑换</span>
                                </c:if>
                            </td>
                            <td>${empty o.username ? '已注销会员' : fn:escapeXml(o.username)}</td>
                            <td>
                                <c:forEach var="item" items="${o.items}" varStatus="st">
                                    <span>${item.productName} ×${item.qty}${st.last ? '' : '、'}</span>
                                </c:forEach>
                                <c:if test="${not empty o.remark}">
                                    <div class="muted">备注：${o.remark}</div>
                                </c:if>
                            </td>
                            <td class="num">¥${o.totalAmount}</td>
                            <td>
                                <c:if test="${o.pointsEarn > 0}">+${o.pointsEarn}</c:if>
                                <c:if test="${o.pointsCost > 0}">-${o.pointsCost}</c:if>
                                <c:if test="${o.pointsEarn == 0 and o.pointsCost == 0}">—</c:if>
                            </td>
                            <td><fmt:formatDate value="${o.createTime}" pattern="MM-dd HH:mm"/></td>
                            <td><span class="badge ${o.statusClass}">${o.statusText}</span></td>
                            <td>
                                <div class="cell-actions">
                                    <c:if test="${o.status eq 0}">
                                        <a class="link-muted" href="${ctx}/adminOrderStatus.action?id=${o.id}&status=1">接单</a>
                                    </c:if>
                                    <c:if test="${o.status eq 1}">
                                        <a class="link-muted" href="${ctx}/adminOrderStatus.action?id=${o.id}&status=2">完成</a>
                                    </c:if>
                                    <c:if test="${o.status eq 0 or o.status eq 1}">
                                        <a class="link-muted" href="${ctx}/adminOrderStatus.action?id=${o.id}&status=3"
                                           onclick="return confirm('确认取消该订单吗？');">取消</a>
                                    </c:if>
                                    <c:if test="${o.status eq 2 or o.status eq 3}">
                                        <span class="muted">已结束</span>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty orders}">
                        <tr>
                            <td colspan="8" style="text-align:center;padding:40px;color:#6f7d75;">暂无订单</td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
