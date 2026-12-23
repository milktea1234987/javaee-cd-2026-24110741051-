package com.milk.util;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 结果集行映射器：把 ResultSet 的当前行转换为一个实体对象。
 */
public interface RowMapper<T> {

    T map(ResultSet rs) throws SQLException;
}
