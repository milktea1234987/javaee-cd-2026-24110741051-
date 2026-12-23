<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="members" scope="request"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>会员管理 · 茶隐后台</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="admin-shell">
    <jsp:include page="/WEB-INF/views/admin/_nav.jsp"/>

    <main class="admin-main">
        <div class="admin-top">
            <div>
                <h1>会员管理</h1>
                <p>会员总数 ${memberCount} 人，可调整积分、冻结账号或删除会员</p>
            </div>
        </div>

        <div class="panel">
            <div class="panel-head">
                <h2>会员列表</h2>
                <span class="spacer"></span>
                <form class="search-form" action="${ctx}/adminMembers.action" method="post">
                    <input class="input" type="text" name="keyword" value="${keyword}" placeholder="搜索账号或手机号">
                    <button class="btn btn-ghost btn-sm" type="submit">搜索</button>
                </form>
            </div>

            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr>
                        <th>会员</th>
                        <th>手机号</th>
                        <th>积分</th>
                        <th>注册时间</th>
                        <th>状态</th>
                        <th>积分调整</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="m" items="${members}">
                        <tr>
                            <td>
                                <div class="cell-name">
                                    <span class="mini-cover cover-milk">${fn:substring(m.username, 0, 1)}</span>
                                    <div>
                                        <div>${fn:escapeXml(m.username)}</div>
                                        <div class="muted">ID ${m.id}</div>
                                    </div>
                                </div>
                            </td>
                            <td>${empty m.phone ? '—' : fn:escapeXml(m.phone)}</td>
                            <td class="num">${m.points}</td>
                            <td><fmt:formatDate value="${m.createTime}" pattern="yyyy-MM-dd"/></td>
                            <td>
                                <span class="tag ${m.status eq 1 ? 'tag--on' : 'tag--off'}">${m.status eq 1 ? '正常' : '已冻结'}</span>
                            </td>
                            <td>
                                <form action="${ctx}/adminMemberPoints.action" method="post">
                                    <input type="hidden" name="userId" value="${m.id}">
                                    <input class="mini-input" type="number" name="points" value="0" step="10" title="正数加分，负数扣分">
                                    <input class="mini-input" type="text" name="remark" placeholder="原因" maxlength="40" style="width:92px;">
                                    <button class="btn btn-ghost btn-sm" type="submit">调整</button>
                                </form>
                            </td>
                            <td>
                                <div class="cell-actions">
                                    <a class="link-muted" href="${ctx}/adminMemberStatus.action?userId=${m.id}">
                                            ${m.status eq 1 ? '冻结' : '恢复'}
                                    </a>
                                    <a class="link-muted" href="${ctx}/adminMemberDelete.action?userId=${m.id}"
                                       onclick="return confirm('确认删除会员「${m.username}」吗？');">删除</a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty members}">
                        <tr>
                            <td colspan="7" style="text-align:center;padding:40px;color:#6f7d75;">没有匹配的会员</td>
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
