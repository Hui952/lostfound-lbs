package com.lostfound.entity;

import java.io.Serializable;

/**
 * 物品分类实体类，对应数据库表 t_category
 */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 分类ID */
    private Integer id;
    /** 分类名称 */
    private String name;
    /** 排序权重（越小越靠前） */
    private Integer sort;
    /** 创建时间 */
    private java.util.Date createTime;

    public Category() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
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
