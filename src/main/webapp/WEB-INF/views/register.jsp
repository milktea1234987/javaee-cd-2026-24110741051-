<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册会员 · 茶隐 CHAYIN</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="auth-shell">
    <section class="auth-visual">
        <div class="auth-visual-inner">
            <span class="brand-seal big">茶</span>
            <h1>入会</h1>
            <p>注册即成为茶隐会员<br>每消费 1 元累积 1 积分</p>
            <p class="visual-quote">「 以茶会友，一期一会。 」</p>
        </div>
    </section>

    <section class="auth-form">
        <div class="auth-card">
            <h2>注册会员</h2>
            <p class="muted">填写以下信息，开启你的茶饮日常</p>

            <s:actionerror cssClass="alert"/>

            <form action="${ctx}/register.action" method="post">
                <label class="field">
                    <span>会员账号</span>
                    <input type="text" name="username" value="${username}" placeholder="2~20 个字符" required>
                </label>
                <div class="form-row">
                    <label class="field">
                        <span>密码</span>
                        <input type="password" name="password" placeholder="至少 6 位" required>
                    </label>
                    <label class="field">
                        <span>确认密码</span>
                        <input type="password" name="confirmPassword" placeholder="再次输入密码" required>
                    </label>
                </div>
                <label class="field">
                    <span>手机号（选填）</span>
                    <input type="text" name="phone" value="${phone}" placeholder="用于门店联系取茶" maxlength="20">
                </label>
                <button class="btn btn-primary btn-block" type="submit">注册并加入茶隐</button>
            </form>

            <div class="auth-foot">
                <span>已有账号？<a href="${ctx}/login.action">直接登录</a></span>
                <a href="${ctx}/index.action">返回茶单</a>
            </div>
        </div>
    </section>
</div>
</body>
</html>
