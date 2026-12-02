package com.lostfound.dao;

import com.lostfound.entity.Favorite;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 收藏数据访问对象（FavoriteDao）
 */
public class FavoriteDao {

    /**
     * 新增收藏
     */
    public int insert(Integer userId, Integer postId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_favorite (user_id, post_id) VALUES (?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, postId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("收藏失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 取消收藏
     */
    public int delete(Integer userId, Integer postId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM t_favorite WHERE user_id = ? AND post_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, postId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("取消收藏失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 判断用户是否已收藏某帖子
     */
    public boolean exists(Integer userId, Integer postId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT id FROM t_favorite WHERE user_id = ? AND post_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, postId);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("查询收藏状态失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 分页查询某用户的收藏列表（联帖子标题/类型/状态）
     */
    public List<Favorite> findByUser(Integer userId, int offset, int pageSize) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Favorite> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT f.*, p.title AS post_title, p.type AS post_type, p.status AS post_status " +
                    "FROM t_favorite f LEFT JOIN t_post p ON f.post_id = p.id " +
                    "WHERE f.user_id = ? AND p.status <> 3 ORDER BY f.create_time DESC LIMIT ?, ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, offset);
            ps.setInt(3, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                Favorite fav = new Favorite();
                fav.setId(rs.getInt("id"));
                fav.setUserId(rs.getInt("user_id"));
                fav.setPostId(rs.getInt("post_id"));
                fav.setCreateTime(rs.getTimestamp("create_time"));
                fav.setPostTitle(rs.getString("post_title"));
                fav.setPostType(rs.getInt("post_type"));
                fav.setPostStatus(rs.getInt("post_status"));
                list.add(fav);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询我的收藏失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 统计某用户的收藏数量
     */
    public long countByUser(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM t_favorite f LEFT JOIN t_post p ON f.post_id = p.id " +
                    "WHERE f.user_id = ? AND p.status <> 3";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计收藏数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}
