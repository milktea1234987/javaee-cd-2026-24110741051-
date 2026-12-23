package com.milk.dao;

import com.milk.entity.PointsRecord;
import com.milk.util.DBUtil;
import com.milk.util.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 积分流水数据访问
 */
public class PointsDao {

    private static final RowMapper<PointsRecord> MAPPER = new RowMapper<PointsRecord>() {
        @Override
        public PointsRecord map(ResultSet rs) throws SQLException {
            PointsRecord record = new PointsRecord();
            record.setId(rs.getInt("id"));
            record.setUserId(rs.getInt("user_id"));
            record.setPoints(rs.getInt("points"));
            record.setType(rs.getString("type"));
            record.setRemark(rs.getString("remark"));
            int orderId = rs.getInt("order_id");
            record.setOrderId(rs.wasNull() ? null : orderId);
            record.setCreateTime(DBUtil.toDate(rs, "create_time"));
            return record;
        }
    };

    public List<PointsRecord> listByUser(int userId) {
        return DBUtil.query("select * from t_points_record where user_id = ? order by id desc",
                MAPPER, userId);
    }

    /** 管理员手动调整积分时补一条流水 */
    public int insert(int userId, int points, String type, String remark) {
        String sql = "insert into t_points_record(user_id, points, type, remark) values(?, ?, ?, ?)";
        return DBUtil.insert(sql, userId, points, type, remark);
    }
}
