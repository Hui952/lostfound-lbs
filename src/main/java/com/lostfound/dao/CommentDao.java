package com.lostfound.dao;

import com.lostfound.entity.Comment;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 留言数据访问对象（CommentDao）
 */
public class CommentDao {

    /**
     * 新增留言
     */
    public int insert(Comment comment) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_comment (post_id, user_id, content) VALUES (?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, comment.getPostId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getContent());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("发表留言失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 查询某帖子的全部留言（联用户昵称头像），按时间正序（最早在前）
     */
    public List<Comment> findByPostId(Integer postId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Comment> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT cm.*, u.nickname, u.avatar FROM t_comment cm " +
                    "LEFT JOIN t_user u ON cm.user_id = u.id " +
                    "WHERE cm.post_id = ? ORDER BY cm.create_time ASC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, postId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Comment c = new Comment();
                c.setId(rs.getInt("id"));
                c.setPostId(rs.getInt("post_id"));
                c.setUserId(rs.getInt("user_id"));
                c.setContent(rs.getString("content"));
                c.setCreateTime(rs.getTimestamp("create_time"));
                c.setNickname(rs.getString("nickname"));
                c.setAvatar(rs.getString("avatar"));
                list.add(c);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询留言列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 分页查询某用户的留言记录（我的留言，联帖子标题）
     */
    public List<Comment> findByUser(Integer userId, int offset, int pageSize) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Comment> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT cm.*, u.nickname, u.avatar, p.title AS post_title " +
                    "FROM t_comment cm " +
                    "LEFT JOIN t_user u ON cm.user_id = u.id " +
                    "LEFT JOIN t_post p ON cm.post_id = p.id " +
                    "WHERE cm.user_id = ? ORDER BY cm.create_time DESC LIMIT ?, ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, offset);
            ps.setInt(3, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                Comment c = new Comment();
                c.setId(rs.getInt("id"));
                c.setPostId(rs.getInt("post_id"));
                c.setUserId(rs.getInt("user_id"));
                c.setContent(rs.getString("content"));
                c.setCreateTime(rs.getTimestamp("create_time"));
                c.setNickname(rs.getString("nickname"));
                c.setAvatar(rs.getString("avatar"));
                list.add(c);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询我的留言失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 统计某用户的留言数量
     */
    public long countByUser(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM t_comment WHERE user_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计留言数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}
