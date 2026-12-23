package com.milk.dao;

import com.milk.entity.User;
import com.milk.util.DBUtil;
import com.milk.util.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 用户数据访问
 */
public class UserDao {

    private static final RowMapper<User> MAPPER = new RowMapper<User>() {
        @Override
        public User map(ResultSet rs) throws SQLException {
            User user = new User();
            user.setId(rs.getInt("id"));
            user.setUsername(rs.getString("username"));
            user.setPassword(rs.getString("password"));
            user.setPhone(rs.getString("phone"));
            user.setPoints(rs.getInt("points"));
            user.setRole(rs.getInt("role"));
            user.setStatus(rs.getInt("status"));
            user.setCreateTime(DBUtil.toDate(rs, "create_time"));
            return user;
        }
    };

    public User findByUsername(String username) {
        return DBUtil.queryOne("select * from t_user where username = ?", MAPPER, username);
    }

    public User findById(int id) {
        return DBUtil.queryOne("select * from t_user where id = ?", MAPPER, id);
    }

    public int insert(User user) {
        String sql = "insert into t_user(username, password, phone, points, `role`, status) values(?, ?, ?, ?, ?, ?)";
        return DBUtil.insert(sql, user.getUsername(), user.getPassword(), user.getPhone(),
                user.getPoints(), user.getRole(), user.getStatus());
    }

    /** 会员列表（不含管理员），keyword 支持账号 / 手机号模糊搜索 */
    public List<User> listMembers(String keyword) {
        String base = "select * from t_user where `role` = 0 ";
        if (keyword == null || keyword.trim().isEmpty()) {
            return DBUtil.query(base + "order by id desc", MAPPER);
        }
        String like = "%" + keyword.trim() + "%";
        return DBUtil.query(base + "and (username like ? or phone like ?) order by id desc", MAPPER, like, like);
    }

    /** 积分增减，自动保证不低于 0 */
    public int addPoints(int userId, int delta) {
        return DBUtil.update("update t_user set points = greatest(points + ?, 0) where id = ?", delta, userId);
    }

    public int updateStatus(int userId, int status) {
        return DBUtil.update("update t_user set status = ? where id = ?", status, userId);
    }

    public int delete(int userId) {
        return DBUtil.update("delete from t_user where id = ? and `role` = 0", userId);
    }

    public long countMembers() {
        return DBUtil.queryCount("select count(*) from t_user where `role` = 0");
    }
}
