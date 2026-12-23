package com.milk.action;

import com.milk.dao.PointsDao;
import com.milk.dao.UserDao;
import com.milk.entity.User;

import java.util.List;

/**
 * 用户相关：注册、登录、退出，以及管理员端的会员管理。
 */
public class UserAction extends BaseAction {

    private static final long serialVersionUID = 1L;

    private final UserDao userDao = new UserDao();
    private final PointsDao pointsDao = new PointsDao();

    // 表单参数
    private String username;
    private String password;
    private String confirmPassword;
    private String phone;
    private String keyword;
    // 后台操作参数
    private int userId;
    private int points;
    private String remark;

    private List<User> members;
    private long memberCount;

    /** 登录：GET 直接进入页面，POST 校验账号密码 */
    public String login() {
        if (username == null || username.trim().isEmpty()) {
            return INPUT;
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !user.getPassword().equals(password)) {
            addActionError("账号或密码不正确，请重新输入");
            return INPUT;
        }
        if (user.getStatus() == 0) {
            addActionError("该会员账号已被冻结，请联系门店");
            return INPUT;
        }
        session.put("user", user);
        return user.isAdmin() ? "admin" : SUCCESS;
    }

    /** 注册 */
    public String register() {
        if (username == null || username.trim().isEmpty()) {
            return INPUT;
        }
        String name = username.trim();
        if (name.length() < 2 || name.length() > 20) {
            addActionError("账号长度需在 2 ~ 20 个字符之间");
            return INPUT;
        }
        if (password == null || password.length() < 6) {
            addActionError("密码至少 6 位");
            return INPUT;
        }
        if (!password.equals(confirmPassword)) {
            addActionError("两次输入的密码不一致");
            return INPUT;
        }
        if (userDao.findByUsername(name) != null) {
            addActionError("该账号已被注册，换一个试试");
            return INPUT;
        }
        User user = new User();
        user.setUsername(name);
        user.setPassword(password);
        user.setPhone(phone);
        user.setPoints(0);
        user.setRole(User.ROLE_MEMBER);
        user.setStatus(1);
        userDao.insert(user);
        setFlash("注册成功，欢迎加入茶隐，请登录");
        return "loginPage";
    }

    /** 退出登录 */
    public String logout() {
        session.clear();
        return SUCCESS;
    }

    // ==================== 管理员：会员管理 ====================

    public String adminMembers() {
        members = userDao.listMembers(keyword);
        memberCount = userDao.countMembers();
        return SUCCESS;
    }

    /** 调整会员积分，delta 可正可负 */
    public String adminMemberPoints() {
        if (points == 0) {
            setFlash("调整值不能为 0");
            return "members";
        }
        userDao.addPoints(userId, points);
        String note = (remark == null || remark.trim().isEmpty()) ? "门店手动调整" : remark.trim();
        pointsDao.insert(userId, points, "ADJUST", note);
        setFlash("积分已调整 " + (points > 0 ? "+" : "") + points);
        return "members";
    }

    /** 冻结 / 恢复会员账号 */
    public String adminMemberStatus() {
        User user = userDao.findById(userId);
        if (user == null || user.isAdmin()) {
            setFlash("该成员不可操作");
            return "members";
        }
        int target = user.getStatus() == 1 ? 0 : 1;
        userDao.updateStatus(userId, target);
        setFlash("已" + (target == 1 ? "恢复" : "冻结") + "会员「" + user.getUsername() + "」");
        return "members";
    }

    /** 删除会员 */
    public String adminMemberDelete() {
        User user = userDao.findById(userId);
        if (user == null || user.isAdmin()) {
            setFlash("该成员不可删除");
            return "members";
        }
        userDao.delete(userId);
        setFlash("已删除会员「" + user.getUsername() + "」");
        return "members";
    }

    // ==================== getter / setter ====================

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<User> getMembers() {
        return members;
    }

    public long getMemberCount() {
        return memberCount;
    }
}
