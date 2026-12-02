package com.lostfound.entity;

import java.io.Serializable;

/**
 * 私信消息实体类，对应数据库表 t_chat
 *
 * 说明：
 *   - from_id 发送人，to_id 接收人；
 *   - post_id 可空，表示这条私信是从哪个帖子发起的（便于回到帖子）；
 *   - is_read 0 未读 / 1 已读。
 */
public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer fromId;
    private Integer toId;
    private Integer postId;
    private String content;
    private Integer isRead;
    private java.util.Date createTime;

    /* ===== 联表扩展字段（展示用，非数据库列） ===== */
    /** 发送人昵称 */
    private String fromNickname;
    /** 发送人头像 */
    private String fromAvatar;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getFromId() { return fromId; }
    public void setFromId(Integer fromId) { this.fromId = fromId; }
    public Integer getToId() { return toId; }
    public void setToId(Integer toId) { this.toId = toId; }
    public Integer getPostId() { return postId; }
    public void setPostId(Integer postId) { this.postId = postId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }
    public java.util.Date getCreateTime() { return createTime; }
    public void setCreateTime(java.util.Date createTime) { this.createTime = createTime; }
    public String getFromNickname() { return fromNickname; }
    public void setFromNickname(String fromNickname) { this.fromNickname = fromNickname; }
    public String getFromAvatar() { return fromAvatar; }
    public void setFromAvatar(String fromAvatar) { this.fromAvatar = fromAvatar; }

    /** 展示用：格式化时间（yyyy-MM-dd HH:mm），避免 JSP 直接输出 Timestamp 的 ".0" */
    public String getTimeText() {
        if (createTime == null) {
            return "";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTime);
    }
}
