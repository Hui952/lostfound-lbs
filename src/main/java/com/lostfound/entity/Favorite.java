package com.lostfound.entity;

import java.io.Serializable;

/**
 * 收藏实体类，对应数据库表 t_favorite
 * （user_id + post_id 唯一，同一用户不能重复收藏同一帖子）
 */
public class Favorite implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 收藏ID */
    private Integer id;
    /** 用户ID */
    private Integer userId;
    /** 帖子ID */
    private Integer postId;
    /** 收藏时间 */
    private java.util.Date createTime;

    /* ============ 以下为联表查询时的扩展展示字段 ============ */

    /** 帖子标题 */
    private String postTitle;
    /** 帖子类型：0寻物 1招领 */
    private Integer postType;
    /** 帖子状态 */
    private Integer postStatus;

    public Favorite() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getPostId() { return postId; }
    public void setPostId(Integer postId) { this.postId = postId; }
    public java.util.Date getCreateTime() { return createTime; }
    public void setCreateTime(java.util.Date createTime) { this.createTime = createTime; }
    public String getPostTitle() { return postTitle; }
    public void setPostTitle(String postTitle) { this.postTitle = postTitle; }
    public Integer getPostType() { return postType; }
    public void setPostType(Integer postType) { this.postType = postType; }
    public Integer getPostStatus() { return postStatus; }
    public void setPostStatus(Integer postStatus) { this.postStatus = postStatus; }

    /** 展示用：格式化时间（yyyy-MM-dd HH:mm），避免 JSP 直接输出 Timestamp 的 ".0" */
    public String getTimeText() {
        if (createTime == null) {
            return "";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTime);
    }
}
