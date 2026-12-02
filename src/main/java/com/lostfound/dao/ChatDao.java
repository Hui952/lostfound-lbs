package com.lostfound.dao;

import com.lostfound.entity.ChatMessage;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 私信数据访问对象（ChatDao）
 *
 * 数据库表 t_chat 结构：
 *   id、from_id（发送人）、to_id（接收人）、post_id（发起私信的帖子，可空）、
 *   content、is_read（0未读 1已读）、create_time
 *
 * 采用单表存储双向消息：A 发给 B 与 B 发给 A 都写入同一张表，
 * 会话关系由 (from_id, to_id) 推导，无需额外会话表。
 */
public class ChatDao {

    /**
     * 发送一条私信
     */
    public int send(Integer fromId, Integer toId, Integer postId, String content) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_chat (from_id, to_id, post_id, content, is_read) VALUES (?, ?, ?, ?, 0)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, fromId);
            ps.setInt(2, toId);
            ps.setObject(3, postId);
            ps.setString(4, content == null ? "" : content);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("发送私信失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 查询当前用户的会话列表（每个联系人只保留最新一条消息）
     *
     * 返回的 Map 键：otherId、otherName、otherAvatar、content、createTime、unread
     */
    public List<Map<String, Object>> listConversations(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        // LinkedHashMap 保序：按最新消息时间倒序
        Map<Integer, Map<String, Object>> grouped = new LinkedHashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT c.id, c.from_id, c.to_id, c.content, c.is_read, c.create_time, " +
                    "  CASE WHEN c.from_id = ? THEN c.to_id ELSE c.from_id END AS other_id, " +
                    "  u.nickname, u.avatar " +
                    "FROM t_chat c JOIN t_user u ON u.id = " +
                    "  (CASE WHEN c.from_id = ? THEN c.to_id ELSE c.from_id END) " +
                    "WHERE c.from_id = ? OR c.to_id = ? " +
                    "ORDER BY c.create_time DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            ps.setInt(4, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Integer otherId = rs.getInt("other_id");
                Map<String, Object> conv = grouped.get(otherId);
                if (conv == null) {
                    // 第一次遇到该联系人 => 这就是最新一条消息
                    conv = new LinkedHashMap<>();
                    conv.put("otherId", otherId);
                    conv.put("otherName", rs.getString("nickname"));
                    conv.put("otherAvatar", rs.getString("avatar"));
                    conv.put("content", rs.getString("content"));
                    java.sql.Timestamp ts = rs.getTimestamp("create_time");
                    conv.put("createTime", ts);
                    conv.put("timeText", ts == null ? ""
                            : new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(ts));
                    conv.put("unread", 0);
                    grouped.put(otherId, conv);
                }
                // 统计对方发给我且未读的条数
                if (rs.getInt("to_id") == userId && rs.getInt("is_read") == 0) {
                    conv.put("unread", ((Integer) conv.get("unread")) + 1);
                }
            }
            return new ArrayList<>(grouped.values());
        } catch (SQLException e) {
            throw new RuntimeException("查询会话列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 查询我与某个联系人的全部消息（按时间正序，便于对话页从上到下展示）
     */
    public List<ChatMessage> listMessages(Integer userId, Integer otherId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<ChatMessage> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT c.*, u.nickname AS from_nickname, u.avatar AS from_avatar " +
                    "FROM t_chat c LEFT JOIN t_user u ON c.from_id = u.id " +
                    "WHERE (c.from_id = ? AND c.to_id = ?) OR (c.from_id = ? AND c.to_id = ?) " +
                    "ORDER BY c.create_time ASC, c.id ASC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, otherId);
            ps.setInt(3, otherId);
            ps.setInt(4, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                ChatMessage m = new ChatMessage();
                m.setId(rs.getInt("id"));
                m.setFromId(rs.getInt("from_id"));
                m.setToId(rs.getInt("to_id"));
                Object postIdObj = rs.getObject("post_id");
                m.setPostId(postIdObj == null ? null : ((Number) postIdObj).intValue());
                m.setContent(rs.getString("content"));
                m.setIsRead(rs.getInt("is_read"));
                m.setCreateTime(rs.getTimestamp("create_time"));
                m.setFromNickname(rs.getString("from_nickname"));
                m.setFromAvatar(rs.getString("from_avatar"));
                list.add(m);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询私信记录失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 把某联系人发给我的未读私信标记为已读
     */
    public int markRead(Integer userId, Integer otherId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_chat SET is_read = 1 WHERE to_id = ? AND from_id = ? AND is_read = 0";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, otherId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("标记私信已读失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 统计当前用户的未读私信总数（导航栏小红点）
     */
    public long countUnread(Integer userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM t_chat WHERE to_id = ? AND is_read = 0";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new RuntimeException("统计未读私信失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}
