package com.lostfound.entity;

import java.io.Serializable;

/**
 * 公告实体类，对应数据库表 t_notice
 */
public class Notice implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 公告ID */
    private Integer id;
    /** 公告标题 */
    private String title;
    /** 公告内容 */
    private String content;
    /** 发布时间 */
    private java.util.Date createTime;

    public Notice() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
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
