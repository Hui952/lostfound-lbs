package com.lostfound.dao;

import com.lostfound.entity.Post;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 帖子数据访问对象（PostDao），封装 t_post 表的增删改查与统计
 *
 * 核心功能：
 * 1. 信息列表：按经纬度计算距离并就近排序（后端球面距离公式）
 * 2. 支持关键词搜索、按寻物/招领类型筛选、按分类筛选、按时间排序、分页
 * 3. 帖子详情、状态流转（待审核/待认领/已归还/删除）
 * 4. 管理员统计（总发布数、成功归还数、分类分布等）
 */
public class PostDao {

    /** 帖子状态常量 */
    public static final int STATUS_PENDING = 0;   // 待审核
    public static final int STATUS_ACTIVE = 1;    // 待认领（已发布）
    public static final int STATUS_RETURNED = 2;  // 已归还
    public static final int STATUS_DELETED = 3;   // 已删除
    public static final int STATUS_REJECTED = 4;  // 审核不通过

    /**
     * 新增帖子（发布）
     */
    public int insert(Post post) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_post (user_id, type, title, description, category_id, " +
                    "image1, image2, image3, location_name, map_x, map_y, lng, lat, contact, anonymous, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setInt(1, post.getUserId());
            ps.setInt(2, post.getType());
            ps.setString(3, post.getTitle());
            ps.setString(4, post.getDescription());
            ps.setObject(5, post.getCategoryId()); // Integer 可为 null
            ps.setString(6, nvl(post.getImage1()));
            ps.setString(7, nvl(post.getImage2()));
            ps.setString(8, nvl(post.getImage3()));
            ps.setString(9, nvl(post.getLocationName()));
            ps.setObject(10, post.getMapX());      // 地图选点百分比坐标，可为 null
            ps.setObject(11, post.getMapY());
            ps.setObject(12, post.getLng());
            ps.setObject(13, post.getLat());
            ps.setString(14, nvl(post.getContact()));
            ps.setInt(15, post.getAnonymous() == null ? 0 : post.getAnonymous());
            ps.setInt(16, STATUS_PENDING); // 新发布帖子默认待审核
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("发布帖子失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 根据ID查询帖子详情（含发布人昵称头像、分类名、收藏数、留言数、申请数）
     *
     * @param id 帖子ID
     * @return Post；不存在返回 null
     */
    public Post findById(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT p.*, u.nickname, u.avatar, c.name AS category_name, " +
                    "  NULL AS distance, " +
                    "  (SELECT COUNT(*) FROM t_favorite f WHERE f.post_id = p.id) AS favorite_count, " +
                    "  (SELECT COUNT(*) FROM t_comment cm WHERE cm.post_id = p.id) AS comment_count, " +
                    "  (SELECT COUNT(*) FROM t_claim cl WHERE cl.post_id = p.id) AS claim_count " +
                    "FROM t_post p " +
                    "LEFT JOIN t_user u ON p.user_id = u.id " +
                    "LEFT JOIN t_category c ON p.category_id = c.id " +
                    "WHERE p.id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询帖子详情失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 分页查询信息列表
     *
     * @param type        类型：0寻物 1招领；null 表示全部
     * @param categoryId  分类ID；null 表示全部
     * @param keyword     关键词（匹配标题或描述）；null 表示全部
     * @param sort        排序：distance=按距离升序 time_desc=最新 time_asc=最旧；null 默认 distance
     * @param userLat     用户纬度（用于距离计算）
     * @param userLng     用户经度（用于距离计算）
     * @param status      帖子状态过滤；null 表示只查已发布(status=1)，管理员传入具体值
     * @param offset      LIMIT 偏移
     * @param pageSize    每页条数
     * @return 帖子列表
     */
    public List<Post> findPage(Integer type, Integer categoryId, String keyword, String sort,
                               Double userLat, Double userLng, Integer status,
                               int offset, int pageSize) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Post> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder();
            List<Object> params = new ArrayList<>();

            sql.append("SELECT p.*, u.nickname, u.avatar, c.name AS category_name, ");

            // 后端距离公式：球面距离（Haversine 的 ACOS 形式），R=6371km
            // distance = 6371 * ACOS(COS(rad(lat1))*COS(rad(lat2))*COS(rad(lng2-lng1)) + SIN(rad(lat1))*SIN(rad(lat2)))
            if (userLat != null && userLng != null) {
                sql.append("ROUND(6371 * ACOS(COS(RADIANS(?)) * COS(RADIANS(p.lat)) * COS(RADIANS(p.lng - ?)) "
                        + "+ SIN(RADIANS(?)) * SIN(RADIANS(p.lat))), 2) AS distance, ");
                params.add(userLat);
                params.add(userLng);
                params.add(userLat);
            } else {
                sql.append("NULL AS distance, ");
            }

            sql.append("  (SELECT COUNT(*) FROM t_favorite f WHERE f.post_id = p.id) AS favorite_count, ")
               .append("  (SELECT COUNT(*) FROM t_comment cm WHERE cm.post_id = p.id) AS comment_count, ")
               .append("  (SELECT COUNT(*) FROM t_claim cl WHERE cl.post_id = p.id) AS claim_count ")
               .append("FROM t_post p ")
               .append("LEFT JOIN t_user u ON p.user_id = u.id ")
               .append("LEFT JOIN t_category c ON p.category_id = c.id ")
               .append("WHERE 1=1 ");

            // 状态过滤：默认只展示已发布（待认领）帖子
            if (status != null) {
                sql.append("AND p.status = ? ");
                params.add(status);
            } else {
                sql.append("AND p.status = ").append(STATUS_ACTIVE).append(" ");
            }

            // 类型筛选：0寻物 / 1招领
            if (type != null) {
                sql.append("AND p.type = ? ");
                params.add(type);
            }

            // 分类筛选
            if (categoryId != null) {
                sql.append("AND p.category_id = ? ");
                params.add(categoryId);
            }

            // 关键词搜索：标题或描述模糊匹配
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append("AND (p.title LIKE ? OR p.description LIKE ?) ");
                String like = "%" + keyword.trim() + "%";
                params.add(like);
                params.add(like);
            }

            // 排序：distance=按距离升序（无经纬度记录排最后），time_desc=最新发布，time_asc=最早发布
            if ("time_desc".equals(sort)) {
                sql.append("ORDER BY p.create_time DESC ");
            } else if ("time_asc".equals(sort)) {
                sql.append("ORDER BY p.create_time ASC ");
            } else {
                sql.append("ORDER BY (distance IS NULL) ASC, distance ASC, p.create_time DESC ");
            }
            sql.append("LIMIT ?, ?");
            params.add(offset);
            params.add(pageSize);

            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询帖子列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 统计信息列表的总记录数（与 findPage 相同条件）
     */
    public long count(Integer type, Integer categoryId, String keyword, Integer status) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM t_post p WHERE 1=1 ");
            List<Object> params = new ArrayList<>();

            if (status != null) {
                sql.append("AND p.status = ? ");
                params.add(status);
            } else {
                sql.append("AND p.status = ").append(STATUS_ACTIVE).append(" ");
            }
            if (type != null) {
                sql.append("AND p.type = ? ");
                params.add(type);
            }
            if (categoryId != null) {
                sql.append("AND p.category_id = ? ");
                params.add(categoryId);
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append("AND (p.title LIKE ? OR p.description LIKE ?) ");
                String like = "%" + keyword.trim() + "%";
                params.add(like);
                params.add(like);
            }

            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计帖子数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 更新帖子状态（审核通过/驳回、删除、标记已归还）
     */
    public int updateStatus(Integer id, Integer status) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_post SET status = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新帖子状态失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 查询某用户发布的帖子（个人中心-我的发布），倒序排列
     */
    public List<Post> findByUser(Integer userId, int offset, int pageSize) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Post> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT p.*, u.nickname AS nickname, u.avatar AS avatar, c.name AS category_name, NULL AS distance, " +
                    "  (SELECT COUNT(*) FROM t_favorite f WHERE f.post_id = p.id) AS favorite_count, " +
                    "  (SELECT COUNT(*) FROM t_comment cm WHERE cm.post_id = p.id) AS comment_count, " +
                    "  (SELECT COUNT(*) FROM t_claim cl WHERE cl.post_id = p.id) AS claim_count " +
                    "FROM t_post p LEFT JOIN t_category c ON p.category_id = c.id " +
                    "  LEFT JOIN t_user u ON p.user_id = u.id " +
                    "WHERE p.user_id = ? AND p.status <> 3 ORDER BY p.create_time DESC LIMIT ?, ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, offset);
            ps.setInt(3, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询我的发布失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 统计某用户发布的帖子数量
     */
    public long countByUser(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM t_post WHERE user_id = ? AND status <> 3";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计我的发布数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /* ==================== 管理员统计 ==================== */

    /**
     * 统计帖子总数（不包含已删除）
     */
    public long countAll() {
        return countByStatus(null);
    }

    /**
     * 按状态统计帖子数
     */
    public long countByStatus(Integer status) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql;
            if (status == null) {
                sql = "SELECT COUNT(*) FROM t_post WHERE status <> 3";
            } else {
                sql = "SELECT COUNT(*) FROM t_post WHERE status = ?";
            }
            ps = conn.prepareStatement(sql);
            if (status != null) {
                ps.setInt(1, status);
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计帖子状态数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 统计成功归还数量（status=2）
     */
    public long countReturned() {
        return countByStatus(STATUS_RETURNED);
    }

    /**
     * 分类分布统计（管理员统计页展示）：返回每行 [分类名, 帖子数]
     */
    public List<String[]> countByCategory() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<String[]> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT c.name, COUNT(p.id) AS cnt FROM t_category c " +
                    "LEFT JOIN t_post p ON p.category_id = c.id AND p.status <> 3 " +
                    "GROUP BY c.id, c.name ORDER BY c.sort ASC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{rs.getString("name"), String.valueOf(rs.getLong("cnt"))});
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("分类统计失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 处理 null 字符串
     */
    private String nvl(String s) {
        return s == null ? "" : s;
    }

    /**
     * 查询结果集 -> Post 实体映射（含联表扩展字段）
     */
    private Post mapRow(ResultSet rs) throws SQLException {
        Post post = new Post();
        post.setId(rs.getInt("id"));
        post.setUserId(rs.getInt("user_id"));
        post.setType(rs.getInt("type"));
        post.setTitle(rs.getString("title"));
        post.setDescription(rs.getString("description"));
        post.setCategoryId(rs.getObject("category_id") == null ? null : rs.getInt("category_id"));
        post.setImage1(rs.getString("image1"));
        post.setImage2(rs.getString("image2"));
        post.setImage3(rs.getString("image3"));
        post.setLocationName(rs.getString("location_name"));
        // 经纬度列：DECIMAL(10,6)，JDBC 可能返回 BigDecimal；统一按 Number 取值
        Object lngObj = rs.getObject("lng");
        Object latObj = rs.getObject("lat");
        post.setLng(lngObj == null ? null : ((Number) lngObj).doubleValue());
        post.setLat(latObj == null ? null : ((Number) latObj).doubleValue());
        // 地图选点百分比坐标（可能为空，表示未在地图上标记）
        Object mapXObj = rs.getObject("map_x");
        Object mapYObj = rs.getObject("map_y");
        post.setMapX(mapXObj == null ? null : ((Number) mapXObj).doubleValue());
        post.setMapY(mapYObj == null ? null : ((Number) mapYObj).doubleValue());
        post.setContact(rs.getString("contact"));
        post.setAnonymous(rs.getInt("anonymous"));
        post.setStatus(rs.getInt("status"));
        post.setCreateTime(rs.getTimestamp("create_time"));
        post.setUpdateTime(rs.getTimestamp("update_time"));
        // 联表扩展字段
        post.setNickname(rs.getString("nickname"));
        post.setAvatar(rs.getString("avatar"));
        post.setCategoryName(rs.getString("category_name"));
        // distance 可能是 BigDecimal（ROUND 的 DECIMAL）或 Double（浮点表达式），统一按 Number 取值
        Object distObj = rs.getObject("distance");
        post.setDistance(distObj == null ? null : ((Number) distObj).doubleValue());
        post.setFavoriteCount(rs.getInt("favorite_count"));
        post.setCommentCount(rs.getInt("comment_count"));
        post.setClaimCount(rs.getInt("claim_count"));
        return post;
    }
}
