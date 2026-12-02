package com.lostfound.entity;

import java.io.Serializable;

/**
 * 留言实体类，对应数据库表 t_comment
 */
public class Comment implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 留言ID */
    private Integer id;
    /** 帖子ID */
    private Integer postId;
    /** 留言用户ID */
    private Integer userId;
    /** 留言内容 */
    private String content;
    /** 留言时间 */
    private java.util.Date createTime;

    /* ============ 以下为联表查询时的扩展展示字段 ============ */

    /** 留言用户昵称 */
    private String nickname;
    /** 留言用户头像 */
    private String avatar;

    public Comment() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPostId() { return postId; }
    public void setPostId(Integer postId) { this.postId = postId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public java.util.Date getCreateTime() { return createTime; }
    public void setCreateTime(java.util.Date createTime) { this.createTime = createTime; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    /** 展示用：格式化时间（yyyy-MM-dd HH:mm），避免 JSP 直接输出 Timestamp 的 ".0" */
    public String getTimeText() {
        if (createTime == null) {
            return "";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTime);
    }
}
