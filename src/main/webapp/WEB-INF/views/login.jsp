<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>会员登录 · 茶隐 CHAYIN</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="auth-shell">
    <section class="auth-visual">
        <div class="auth-visual-inner">
            <span class="brand-seal big">茶</span>
            <h1>茶隐</h1>
            <p>鲜奶与原叶的相逢<br>是东方最温柔的味道</p>
            <p class="visual-quote">「 一杯茶，留一段闲。 」</p>
        </div>
    </section>

    <section class="auth-form">
        <div class="auth-card">
            <h2>会员登录</h2>
            <p class="muted">登录后可下单点茶、累积积分、兑换好茶</p>

            <s:actionerror cssClass="alert"/>

            <form action="${ctx}/login.action" method="post">
                <label class="field">
                    <span>账号</span>
                    <input type="text" name="username" value="${username}" placeholder="请输入会员账号" autocomplete="username" required>
                </label>
                <label class="field">
                    <span>密码</span>
                    <input type="password" name="password" placeholder="请输入密码" autocomplete="current-password" required>
                </label>
                <button class="btn btn-primary btn-block" type="submit">进入茶隐</button>
            </form>

            <div class="auth-foot">
                <span>还没有账号？<a href="${ctx}/register.action">立即注册</a></span>
                <a href="${ctx}/index.action">先去逛茶单</a>
            </div>

            <div class="auth-demo">
                演示账号：会员 test / 123456　｜　管理员 admin / admin123
            </div>
        </div>
    </section>
</div>
</body>
</html>
