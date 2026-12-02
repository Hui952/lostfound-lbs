package com.lostfound.entity;

import java.io.Serializable;

/**
 * 认领申请实体类，对应数据库表 t_claim
 *
 * 申请状态 status：
 *   0 = 待审核（发布人还未处理）
 *   1 = 已通过（发布人确认物品属于申请人，帖子随之变为"已归还"）
 *   2 = 已拒绝
 */
public class Claim implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 申请ID */
    private Integer id;
    /** 帖子ID */
    private Integer postId;
    /** 申请人用户ID */
    private Integer applicantId;
    /** 认领说明（物品特征等） */
    private String message;
    /** 申请人联系方式 */
    private String contact;
    /** 状态：0待审核 1已通过 2已拒绝 */
    private Integer status;
    /** 申请时间 */
    private java.util.Date createTime;

    /* ============ 以下为联表查询时的扩展展示字段 ============ */

    /** 申请人昵称（联表 t_user 查出） */
    private String applicantNickname;
    /** 帖子标题（联表 t_post 查出） */
    private String postTitle;

    public Claim() {
    }

    /** 展示用：申请状态文本 */
    public String getStatusText() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已拒绝";
            default: return "未知";
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPostId() { return postId; }
    public void setPostId(Integer postId) { this.postId = postId; }
    public Integer getApplicantId() { return applicantId; }
    public void setApplicantId(Integer applicantId) { this.applicantId = applicantId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public java.util.Date getCreateTime() { return createTime; }
    public void setCreateTime(java.util.Date createTime) { this.createTime = createTime; }
    public String getApplicantNickname() { return applicantNickname; }
    public void setApplicantNickname(String applicantNickname) { this.applicantNickname = applicantNickname; }
    public String getPostTitle() { return postTitle; }
    public void setPostTitle(String postTitle) { this.postTitle = postTitle; }

    /** 展示用：格式化时间（yyyy-MM-dd HH:mm），避免 JSP 直接输出 Timestamp 的 ".0" */
    public String getTimeText() {
        if (createTime == null) {
            return "";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTime);
    }
}
