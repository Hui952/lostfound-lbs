package com.lostfound.dao;

import com.lostfound.entity.Notice;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 公告数据访问对象（NoticeDao）
 */
public class NoticeDao {

    /**
     * 查询全部公告（按时间倒序，最新在前）
     */
    public List<Notice> listAll() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Notice> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_notice ORDER BY create_time DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询公告列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 查询最新一条公告（首页展示用）
     */
    public Notice findLatest() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_notice ORDER BY create_time DESC LIMIT 1";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询最新公告失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 根据ID查询公告
     */
    public Notice findById(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_notice WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询公告失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 新增公告
     */
    public int insert(String title, String content) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_notice (title, content) VALUES (?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, content);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增公告失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 修改公告
     */
    public int update(Integer id, String title, String content) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_notice SET title = ?, content = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, title);
            ps.setString(2, content);
            ps.setInt(3, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改公告失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 删除公告
     */
    public int delete(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM t_notice WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除公告失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 查询结果集 -> Notice 实体映射
     */
    private Notice mapRow(ResultSet rs) throws SQLException {
        Notice n = new Notice();
        n.setId(rs.getInt("id"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        n.setCreateTime(rs.getTimestamp("create_time"));
        return n;
    }
}
