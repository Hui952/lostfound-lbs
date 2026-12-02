package com.lostfound.dao;

import com.lostfound.entity.User;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问对象（UserDao），封装 t_user 表的增删改查
 */
public class UserDao {

    /**
     * 根据用户名查询用户（注册查重、登录校验用）
     */
    public User findByUsername(String username) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_user WHERE username = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 根据ID查询用户
     */
    public User findById(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_user WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 新增用户（注册）
     */
    public int insert(User user) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_user (username, password, nickname, phone, role, status) VALUES (?, ?, ?, ?, 0, 1)";
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getNickname());
            ps.setString(4, user.getPhone() == null ? "" : user.getPhone());
            ps.executeUpdate();
            // 取回自增主键
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("新增用户失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 修改个人资料（昵称、头像、电话）
     */
    public int updateProfile(Integer id, String nickname, String avatar, String phone) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_user SET nickname = ?, phone = ?, avatar = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, nickname);
            ps.setString(2, phone == null ? "" : phone);
            ps.setString(3, avatar == null ? "" : avatar);
            ps.setInt(4, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改个人资料失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 修改密码（旧密码校验在 Servlet 中完成）
     */
    public int updatePassword(Integer id, String newPasswordMd5) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_user SET password = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, newPasswordMd5);
            ps.setInt(2, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改密码失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 设置用户状态（管理员禁用/启用）
     */
    public int updateStatus(Integer id, Integer status) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_user SET status = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新用户状态失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 分页查询用户列表（管理员），支持按用户名/昵称关键词模糊搜索
     */
    public List<User> findPage(String keyword, int offset, int pageSize) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT * FROM t_user WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append("AND (username LIKE ? OR nickname LIKE ?) ");
                String like = "%" + keyword.trim() + "%";
                params.add(like);
                params.add(like);
            }
            sql.append("ORDER BY id DESC LIMIT ?, ?");
            ps = conn.prepareStatement(sql.toString());
            int i = 1;
            for (Object p : params) {
                ps.setObject(i++, p);
            }
            ps.setInt(i++, offset);
            ps.setInt(i, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 统计用户总数（管理员），支持关键词
     */
    public long count(String keyword) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM t_user WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append("AND (username LIKE ? OR nickname LIKE ?) ");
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
            throw new RuntimeException("统计用户数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 查询结果集 -> User 实体映射
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setNickname(rs.getString("nickname"));
        user.setAvatar(rs.getString("avatar"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getInt("role"));
        user.setStatus(rs.getInt("status"));
        user.setCreateTime(rs.getTimestamp("create_time"));
        return user;
    }
}
