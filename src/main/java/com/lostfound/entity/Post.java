package com.lostfound.entity;

import java.io.Serializable;

/**
 * 失物招领帖子实体类，对应数据库表 t_post
 *
 * 帖子状态 status：
 *   0 = 待审核（发布后等待管理员审核）
 *   1 = 待认领（已审核通过，正在寻找失主/失物）
 *   2 = 已归还（认领申请被发布人审核通过，完成归还）
 *   3 = 已删除（逻辑删除，用户或管理员删除）
 *   4 = 审核不通过
 *
 * 帖子类型 type：
 *   0 = 寻物（丢东西了，找别人归还）
 *   1 = 招领（捡到东西了，等失主认领）
 */
public class Post implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    private Integer id;
    /** 发布人用户ID */
    private Integer userId;
    /** 类型：0寻物 1招领 */
    private Integer type;
    /** 标题 */
    private String title;
    /** 物品详细描述 */
    private String description;
    /** 物品分类ID */
    private Integer categoryId;
    /** 图片1路径 */
    private String image1;
    /** 图片2路径 */
    private String image2;
    /** 图片3路径 */
    private String image3;
    /** 地点文字描述 */
    private String locationName;
    /** 经度 */
    private Double lng;
    /** 纬度 */
    private Double lat;
    /** 地图选点横坐标：相对底图宽度的百分比（0-100） */
    private Double mapX;
    /** 地图选点纵坐标：相对底图高度的百分比（0-100） */
    private Double mapY;
    /** 联系方式 */
    private String contact;
    /** 是否匿名：0实名 1匿名 */
    private Integer anonymous;
    /** 状态：0待审核 1待认领 2已归还 3已删除 4审核不通过 */
    private Integer status;
    /** 发布时间 */
    private java.util.Date createTime;
    /** 更新时间 */
    private java.util.Date updateTime;

    /* ============ 以下为联表查询时的扩展展示字段（非数据库列） ============ */

    /** 发布人昵称（联表 t_user 查出） */
    private String nickname;
    /** 发布人头像（联表 t_user 查出） */
    private String avatar;
    /** 分类名称（联表 t_category 查出） */
    private String categoryName;
    /** 与查询点的距离（公里，SQL 公式计算） */
    private Double distance;
    /** 收藏数量 */
    private Integer favoriteCount;
    /** 留言数量 */
    private Integer commentCount;
    /** 认领申请数量 */
    private Integer claimCount;
    /** 当前登录用户是否已收藏 */
    private boolean favorited;

    public Post() {
    }

    /** 是否为寻物帖 */
    public boolean isLost() {
        return type != null && type == 0;
    }

    /** 展示用：匿名发布时显示"匿名用户" */
    public String getDisplayNickname() {
        return (anonymous != null && anonymous == 1) ? "匿名用户" : (nickname == null ? "未知用户" : nickname);
    }

    /** 展示用：状态文本 */
    public String getStatusText() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0: return "待审核";
            case 1: return "待认领";
            case 2: return "已归还";
            case 3: return "已删除";
            case 4: return "审核不通过";
            default: return "未知";
        }
    }

    /** 展示用：类型文本 */
    public String getTypeText() {
        return (type != null && type == 1) ? "招领" : "寻物";
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getType() { return type; }
    public void setType(Integer type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getImage1() { return image1; }
    public void setImage1(String image1) { this.image1 = image1; }
    public String getImage2() { return image2; }
    public void setImage2(String image2) { this.image2 = image2; }
    public String getImage3() { return image3; }
    public void setImage3(String image3) { this.image3 = image3; }
    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getMapX() { return mapX; }
    public void setMapX(Double mapX) { this.mapX = mapX; }
    public Double getMapY() { return mapY; }
    public void setMapY(Double mapY) { this.mapY = mapY; }
    /** 展示用：是否在地图上标记了位置 */
    public boolean isMapped() { return mapX != null && mapY != null; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public Integer getAnonymous() { return anonymous; }
    public void setAnonymous(Integer anonymous) { this.anonymous = anonymous; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public java.util.Date getCreateTime() { return createTime; }
    public void setCreateTime(java.util.Date createTime) { this.createTime = createTime; }
    public java.util.Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(java.util.Date updateTime) { this.updateTime = updateTime; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Double getDistance() { return distance; }
    public void setDistance(Double distance) { this.distance = distance; }
    public Integer getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(Integer favoriteCount) { this.favoriteCount = favoriteCount; }
    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }
    public Integer getClaimCount() { return claimCount; }
    public void setClaimCount(Integer claimCount) { this.claimCount = claimCount; }
    public boolean isFavorited() { return favorited; }
    public void setFavorited(boolean favorited) { this.favorited = favorited; }

    /** 距离格式化：1公里内显示米，否则显示公里 */
    public String getDistanceText() {
        if (distance == null) {
            return "未知";
        }
        if (distance < 1) {
            return (int) (distance * 1000) + " m";
        }
        return String.format("%.1f km", distance);
    }

    /** 展示用：格式化时间（yyyy-MM-dd HH:mm），避免 JSP 直接输出 Timestamp 的 ".0" */
    public String getTimeText() {
        if (createTime == null) {
            return "";
        }
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTime);
    }
}
