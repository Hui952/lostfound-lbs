package com.lostfound.entity;

import java.io.Serializable;

/**
 * 用户实体类，对应数据库表 t_user
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Integer id;
    /** 登录用户名（唯一） */
    private String username;
    /** 密码（MD5加密存储） */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 头像路径（/pic/xxx.jpg，空串表示默认头像） */
    private String avatar;
    /** 联系电话 */
    private String phone;
    /** 角色：0普通用户 1管理员 */
    private Integer role;
    /** 状态：1正常 0禁用 */
    private Integer status;
    /** 注册时间 */
    private java.util.Date createTime;

    public User() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }

    /** 默认头像：系统内置头像路径（可自行替换 static/images 下的图片） */
    public String getAvatarUrl() {
        return (avatar == null || avatar.isEmpty()) ? "static/images/default_avatar.png" : avatar;
    }

    /** 展示用：格式化时间（yyyy-MM-dd HH:mm），避免 JSP 直接输出 Timestamp 的 ".0" */
    public String getTimeText() {
        if (createTime == null) {
            return "";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTime);
    }
}
