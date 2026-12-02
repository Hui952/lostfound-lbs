package com.lostfound.entity;

import java.io.Serializable;

/**
 * 消息通知实体类，对应数据库表 t_message
 *
 * 消息类型 type：
 *   claim    = 认领申请相关（申请提交/审核结果通知）
 *   audit    = 帖子审核结果通知
 *   system   = 系统消息
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 消息ID */
    private Integer id;
    /** 接收用户ID */
    private Integer userId;
    /** 消息类型：claim/audit/system */
    private String type;
    /** 消息标题 */
    private String title;
    /** 消息内容 */
    private String content;
    /** 关联帖子ID（认领/审核类消息可点击跳转到对应帖子，可为空） */
    private Integer postId;
    /** 是否已读：0未读 1已读 */
    private Integer isRead;
    /** 消息时间 */
    private java.util.Date createTime;

    public Message() {
    }

    /** 展示用：是否未读 */
    public boolean isUnread() {
        return isRead == null || isRead == 0;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getPostId() { return postId; }
    public void setPostId(Integer postId) { this.postId = postId; }
    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }
    public java.util.Date getCreateTime() { return createTime; }
    public void setCreateTime(java.util.Date createTime) { this.createTime = createTime; }

    /** 展示用：格式化时间（yyyy-MM-dd HH:mm），避免 JSP 直接输出 Timestamp 的 ".0" */
    public String getTimeText() {
        if (createTime == null) {
            return "";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTime);
    }
}
