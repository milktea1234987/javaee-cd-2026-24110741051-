<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="products" scope="request"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>饮品管理 · 茶隐后台</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="admin-shell">
    <jsp:include page="/WEB-INF/views/admin/_nav.jsp"/>

    <main class="admin-main">
        <div class="admin-top">
            <div>
                <h1>饮品管理</h1>
                <p>共 ${fn:length(products)} 款饮品，支持新增、编辑、上下架与删除</p>
            </div>
            <a class="btn btn-primary" href="${ctx}/adminProductEdit.action">＋ 新增饮品</a>
        </div>

        <div class="panel">
            <div class="panel-head">
                <h2>茶单列表</h2>
                <span class="spacer"></span>
                <span class="muted">下架饮品不在前台展示</span>
            </div>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>饮品</th>
                        <th>分类</th>
                        <th>售价</th>
                        <th>兑换积分</th>
                        <th>销量</th>
                        <th>状态</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="p" items="${products}">
                        <tr>
                            <td>
                                <div class="cell-name">
                                    <span class="mini-cover ${p.coverClass}">${fn:substring(p.name, 0, 1)}</span>
                                    <div>
                                        <div>${p.name}</div>
                                        <div class="muted">${p.description}</div>
                                    </div>
                                </div>
                            </td>
                            <td><span class="tag">${p.category}</span></td>
                            <td class="num">¥${p.price}</td>
                            <td>${p.pointsPrice}</td>
                            <td>${p.sales}</td>
                            <td>
                                <span class="tag ${p.status eq 1 ? 'tag--on' : 'tag--off'}">${p.statusText}</span>
                            </td>
                            <td>
                                <div class="cell-actions">
                                    <a class="link-muted" href="${ctx}/adminProductEdit.action?id=${p.id}">编辑</a>
                                    <a class="link-muted" href="${ctx}/adminProductToggle.action?id=${p.id}">${p.status eq 1 ? '下架' : '上架'}</a>
                                    <a class="link-muted" href="${ctx}/adminProductDelete.action?id=${p.id}"
                                       onclick="return confirm('删除后不可恢复，确认删除「${p.name}」吗？');">删除</a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty products}">
                        <tr>
                            <td colspan="7" style="text-align:center;padding:40px;color:#6f7d75;">还没有饮品，点击右上角新增</td>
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
