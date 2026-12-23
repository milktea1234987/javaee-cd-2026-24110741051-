package com.milk.action;

import com.milk.dao.ProductDao;
import com.milk.entity.Product;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 饮品：前台茶单展示 + 后台增删改查。
 */
public class ProductAction extends BaseAction {

    private static final long serialVersionUID = 1L;

    private final ProductDao productDao = new ProductDao();

    private List<Product> products;
    private List<String> categories = Arrays.asList("鲜奶茶", "果茶", "纯茶");

    private Integer id;
    private String name;
    private String category;
    private BigDecimal price;
    private String description;
    private String image;
    private int status = 1;

    /** 前台茶单，category 为空展示全部 */
    public String index() {
        products = productDao.listOnSale(category);
        return SUCCESS;
    }

    // ==================== 后台：饮品管理 ====================

    public String adminList() {
        products = productDao.listAll();
        return SUCCESS;
    }

    /** 进入新增 / 编辑页 */
    public String edit() {
        if (id != null && id > 0) {
            Product product = productDao.findById(id);
            if (product == null) {
                setFlash("饮品不存在或已被删除");
                return "list";
            }
            name = product.getName();
            category = product.getCategory();
            price = product.getPrice();
            description = product.getDescription();
            image = product.getImage();
            status = product.getStatus();
        }
        return SUCCESS;
    }

    /** 保存（有 id 为更新，无 id 为新增） */
    public String save() {
        if (name == null || name.trim().isEmpty() || price == null
                || category == null || category.trim().isEmpty()) {
            setFlash("饮品名称、分类和价格都必须填写");
            return "list";
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            setFlash("价格不能为负数");
            return "list";
        }
        Product product = new Product();
        product.setName(name.trim());
        product.setCategory(category);
        product.setPrice(price);
        product.setDescription(description);
        product.setImage(image);
        product.setStatus(status);

        if (id != null && id > 0) {
            product.setId(id);
            productDao.update(product);
            setFlash("已保存「" + product.getName() + "」");
        } else {
            productDao.insert(product);
            setFlash("已新增「" + product.getName() + "」");
        }
        return "list";
    }

    public String delete() {
        if (id != null && id > 0) {
            productDao.delete(id);
            setFlash("饮品已删除");
        }
        return "list";
    }

    /** 上架 / 下架切换 */
    public String toggle() {
        if (id != null && id > 0) {
            productDao.toggleStatus(id);
            setFlash("上下架状态已更新");
        }
        return "list";
    }

    // ==================== getter / setter ====================

    public List<Product> getProducts() {
        return products;
    }

    public List<String> getCategories() {
        return categories;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
