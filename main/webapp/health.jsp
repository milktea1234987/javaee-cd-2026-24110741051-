<%@ page contentType="application/json;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.milk.util.DBUtil" %>
<%@ page import="java.sql.Connection" %>
<%-- 实验七部署加固：健康检查页，用于部署后快速验证应用与数据库连通性 --%>
<%
    String dbState;
    try (Connection conn = DBUtil.getConnection()) {
        dbState = "mysql://127.0.0.1:3306/milk_tea 连接正常";
    } catch (Exception e) {
        dbState = "数据库连接失败：" + e.getMessage();
    }
    String status = dbState.contains("正常") ? "UP" : "DOWN";
    String app = "milk (茶隐 CHAYIN)";
    String serverTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
    String javaVersion = System.getProperty("java.version");
    String container = getServletContext().getServerInfo();
%>{"status":"<%= status %>","app":"<%= app %>","db":"<%= dbState %>","serverTime":"<%= serverTime %>","javaVersion":"<%= javaVersion %>","servletContainer":"<%= container %>"}
