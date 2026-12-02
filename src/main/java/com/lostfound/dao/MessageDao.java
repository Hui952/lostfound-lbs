package com.lostfound.dao;

import com.lostfound.entity.Message;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息通知数据访问对象（MessageDao）
 *
 * 消息来源：
 *   - 帖子被提交认领申请 -> 通知发布人
 *   - 认领申请被通过/拒绝 -> 通知申请人
 *   - 帖子审核结果 -> 通知发布人
 */
public class MessageDao {

    /**
     * 新增消息（无关联帖子）
     */
    public int insert(Integer userId, String type, String title, String content) {
        return insert(userId, type, title, content, null);
    }

    /**
     * 新增消息（带关联帖子ID，用户点击消息可跳转到对应帖子详情）
     */
    public int insert(Integer userId, String type, String title, String content, Integer postId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_message (user_id, type, title, content, post_id) VALUES (?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, type == null ? "system" : type);
            ps.setString(3, title == null ? "" : title);
            ps.setString(4, content == null ? "" : content);
            ps.setObject(5, postId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("发送消息失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 查询某用户的消息列表（按时间倒序）
     */
    public List<Message> findByUser(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Message> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_message WHERE user_id = ? ORDER BY create_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Message m = new Message();
                m.setId(rs.getInt("id"));
                m.setUserId(rs.getInt("user_id"));
                m.setType(rs.getString("type"));
                m.setTitle(rs.getString("title"));
                m.setContent(rs.getString("content"));
                Object postIdObj = rs.getObject("post_id");
                m.setPostId(postIdObj == null ? null : ((Number) postIdObj).intValue());
                m.setIsRead(rs.getInt("is_read"));
                m.setCreateTime(rs.getTimestamp("create_time"));
                list.add(m);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询消息列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 统计某用户的未读消息数量（导航栏小红点提示）
     */
    public long countUnread(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM t_message WHERE user_id = ? AND is_read = 0";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计未读消息失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 将某用户的全部消息标记为已读
     */
    public int markAllRead(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_message SET is_read = 1 WHERE user_id = ? AND is_read = 0";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("标记已读失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }
}
