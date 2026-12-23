package com.milk.dao;

import com.milk.entity.Product;
import com.milk.util.DBUtil;
import com.milk.util.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 饮品数据访问
 */
public class ProductDao {

    private static final RowMapper<Product> MAPPER = new RowMapper<Product>() {
        @Override
        public Product map(ResultSet rs) throws SQLException {
            Product p = new Product();
            p.setId(rs.getInt("id"));
            p.setName(rs.getString("name"));
            p.setCategory(rs.getString("category"));
            p.setPrice(rs.getBigDecimal("price"));
            p.setDescription(rs.getString("description"));
            p.setImage(rs.getString("image"));
            p.setStatus(rs.getInt("status"));
            p.setSales(rs.getInt("sales"));
            p.setCreateTime(DBUtil.toDate(rs, "create_time"));
            return p;
        }
    };

    /** 前台在售饮品，category 为空表示全部 */
    public List<Product> listOnSale(String category) {
        if (category == null || category.trim().isEmpty()) {
            return DBUtil.query("select * from t_product where status = 1 order by id", MAPPER);
        }
        return DBUtil.query("select * from t_product where status = 1 and category = ? order by id",
                MAPPER, category);
    }

    /** 后台全部饮品 */
    public List<Product> listAll() {
        return DBUtil.query("select * from t_product order by category, id", MAPPER);
    }

    public List<Product> listByCategory(String category) {
        return DBUtil.query("select * from t_product where category = ? order by id", MAPPER, category);
    }

    public Product findById(int id) {
        return DBUtil.queryOne("select * from t_product where id = ?", MAPPER, id);
    }

    public int insert(Product p) {
        String sql = "insert into t_product(name, category, price, description, image, status) values(?, ?, ?, ?, ?, ?)";
        return DBUtil.insert(sql, p.getName(), p.getCategory(), p.getPrice(), p.getDescription(),
                p.getImage(), p.getStatus());
    }

    public int update(Product p) {
        String sql = "update t_product set name = ?, category = ?, price = ?, description = ?, image = ?, status = ? where id = ?";
        return DBUtil.update(sql, p.getName(), p.getCategory(), p.getPrice(), p.getDescription(),
                p.getImage(), p.getStatus(), p.getId());
    }

    public int delete(int id) {
        return DBUtil.update("delete from t_product where id = ?", id);
    }

    /** 上架 / 下架切换 */
    public int toggleStatus(int id) {
        return DBUtil.update("update t_product set status = 1 - status where id = ?", id);
    }

    public long countAll() {
        return DBUtil.queryCount("select count(*) from t_product");
    }
}
