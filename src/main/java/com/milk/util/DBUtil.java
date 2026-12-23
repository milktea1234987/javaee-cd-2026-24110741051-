package com.milk.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * 轻量级 JDBC 工具类。
 * <p>
 * 负责：读取 db.properties、加载驱动、获取连接、参数绑定、通用增删改查、结果集映射。
 * 所有 SQL 均使用 PreparedStatement，避免 SQL 注入。
 */
public final class DBUtil {

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
            String driver = props.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver");
            Class.forName(driver);
        } catch (Exception e) {
            throw new ExceptionInInitializerError("数据库驱动加载失败：" + e.getMessage());
        }
        URL = firstNonNull(System.getProperty("milk.db.url"),
                props.getProperty("jdbc.url",
                        "jdbc:mysql://localhost:3306/milk_tea?useUnicode=true&characterEncoding=utf8"
                                + "&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"));
        USERNAME = firstNonNull(System.getProperty("milk.db.username"),
                props.getProperty("jdbc.username", "root"));
        PASSWORD = firstNonNull(System.getProperty("milk.db.password"),
                props.getProperty("jdbc.password", "123456"));
    }

    /** 部署加固：允许通过 Tomcat setenv 注入 -D 系统属性覆盖打包时的配置 */
    private static String firstNonNull(String a, String b) {
        return (a == null || a.trim().isEmpty()) ? b : a.trim();
    }

    private DBUtil() {
    }

    /** 获取数据库连接 */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /** 静默关闭资源，顺序无所谓 */
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception ignored) {
                    // 关闭异常忽略即可
                }
            }
        }
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    /** 执行 insert / update / delete，返回影响行数 */
    public static int update(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("SQL 更新失败：" + sql, e);
        } finally {
            close(ps, conn);
        }
    }

    /** 执行 insert 并返回自增主键 */
    public static int insert(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, params);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("SQL 插入失败：" + sql, e);
        } finally {
            close(rs, ps, conn);
        }
    }

    /** 查询列表 */
    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = new ArrayList<T>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, params);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapper.map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("SQL 查询失败：" + sql, e);
        } finally {
            close(rs, ps, conn);
        }
    }

    /** 查询单条记录，无结果返回 null */
    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 统计（count / sum 等单值查询） */
    public static long queryCount(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, params);
            rs = ps.executeQuery();
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new RuntimeException("SQL 统计失败：" + sql, e);
        } finally {
            close(rs, ps, conn);
        }
    }

    /** 把结果集中的 DATETIME 列转成 java.util.Date，便于 JSP 的 fmt:formatDate 展示 */
    public static Date toDate(ResultSet rs, String column) throws SQLException {
        Timestamp ts = rs.getTimestamp(column);
        return ts == null ? null : new Date(ts.getTime());
    }
}
