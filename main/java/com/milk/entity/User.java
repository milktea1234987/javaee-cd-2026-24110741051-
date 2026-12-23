package com.milk.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户（会员 / 管理员）
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int ROLE_MEMBER = 0;
    public static final int ROLE_ADMIN = 1;

    private int id;
    private String username;
    private String password;
    private String phone;
    private int points;
    /** 0-会员 1-管理员 */
    private int role;
    /** 1-正常 0-禁用 */
    private int status;
    private Date createTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getRole() {
        return role;
    }

    public void setRole(int role) {
        this.role = role;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public boolean isAdmin() {
        return role == ROLE_ADMIN;
    }

    public String getRoleText() {
        return role == ROLE_ADMIN ? "管理员" : "会员";
    }
}
