<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- 项目入口：直接跳转到 Struts2 的首页 Action --%>
<% response.sendRedirect(request.getContextPath() + "/index.action"); %>
