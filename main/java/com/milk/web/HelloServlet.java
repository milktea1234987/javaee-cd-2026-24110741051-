package com.milk.web;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 实验一：Servlet 基础示例。
 * 映射 /hello，观察生命周期并输出服务器时间与自定义信息。
 */
@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    public void init() {
        // 生命周期第 1 步：仅在第 1 次请求（或容器启动）时执行一次
        System.out.println("[HelloServlet] init() -> Servlet 已初始化");
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 生命周期第 2 步：每次请求都会经过 service()，再分发到 doGet/doPost
        System.out.println("[HelloServlet] service() -> " + req.getMethod()
                + " " + req.getRequestURI());
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        // 关键：设置内容类型与字符编码，避免中文乱码
        resp.setContentType("text/html;charset=UTF-8");
        req.setCharacterEncoding("UTF-8");

        // 可选请求参数 name，缺省为“游客”
        String name = req.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            name = "游客";
        }

        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        PrintWriter out = resp.getWriter();
        out.println("Hello, JavaEE8!");
        out.println("你好，" + name + "，欢迎来到 JavaEE8 + Tomcat9 的世界。");
        out.println("当前服务器时间：" + time);
        out.println("Servlet 已初始化，本次请求由 service() 方法处理。");
        out.flush();
    }

    @Override
    public void destroy() {
        // 生命周期第 3 步：应用停止/重部署时执行一次
        System.out.println("[HelloServlet] destroy() -> Servlet 已销毁，释放资源");
    }
}
