<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="products" scope="request"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty id ? '新增饮品' : '编辑饮品'} · 茶隐后台</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="admin-shell">
    <jsp:include page="/WEB-INF/views/admin/_nav.jsp"/>

    <main class="admin-main">
        <div class="admin-top">
            <div>
                <h1>${empty id ? '新增饮品' : '编辑饮品'}</h1>
                <p>填写饮品信息，保存后立即生效</p>
            </div>
            <a class="btn btn-ghost" href="${ctx}/adminProducts.action">返回列表</a>
        </div>

        <div class="panel">
            <form class="admin-form" action="${ctx}/adminProductSave.action" method="post">
                <c:if test="${not empty id}">
                    <input type="hidden" name="id" value="${id}">
                </c:if>

                <label class="field">
                    <span>饮品名称</span>
                    <input type="text" name="name" value="${name}" maxlength="40" placeholder="如：伯牙绝弦" required>
                </label>

                <div class="form-row">
                    <label class="field">
                        <span>所属分类</span>
                        <select name="category">
                            <c:forEach var="c" items="${categories}">
                                <option value="${c}" ${category eq c ? 'selected' : ''}>${c}</option>
                            </c:forEach>
                        </select>
                    </label>
                    <label class="field">
                        <span>售价（元）</span>
                        <input type="number" name="price" value="${price}" step="0.01" min="0" placeholder="18.00" required>
                    </label>
                </div>

                <label class="field">
                    <span>卖点描述</span>
                    <textarea name="description" maxlength="200" placeholder="如：茉莉雪芽打底，鲜奶轻抚，回甘清冽">${description}</textarea>
                </label>

                <label class="field">
                    <span>封面图地址（选填，留空使用文字封面）</span>
                    <input type="text" name="image" value="${image}" maxlength="200" placeholder="https://...">
                </label>

                <label class="field">
                    <span>上架状态</span>
                    <select name="status">
                        <option value="1" ${status eq 1 ? 'selected' : ''}>上架（前台可见）</option>
                        <option value="0" ${status eq 0 ? 'selected' : ''}>下架（前台隐藏）</option>
                    </select>
                </label>

                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">保存饮品</button>
                    <a class="btn btn-ghost" href="${ctx}/adminProducts.action">取消</a>
                </div>
            </form>
        </div>
    </main>
</div>
</body>
</html>
