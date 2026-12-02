package com.lostfound.dao;

import com.lostfound.entity.Category;
import com.lostfound.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 物品分类数据访问对象（CategoryDao），封装 t_category 表的增删改查
 */
public class CategoryDao {

    /**
     * 查询全部分类（按 sort 排序）
     */
    public List<Category> listAll() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Category> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_category ORDER BY sort ASC, id ASC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询分类列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 根据ID查询分类
     */
    public Category findById(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM t_category WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询分类失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 新增分类
     */
    public int insert(String name, int sort) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO t_category (name, sort) VALUES (?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, sort);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增分类失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 修改分类
     */
    public int update(Integer id, String name, int sort) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE t_category SET name = ?, sort = ? WHERE id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, sort);
            ps.setInt(3, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改分类失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /**
     * 删除分类（先检查是否有帖子在使用该分类，有则不允许删除）
     *
     * @return true=删除成功；false=该分类下存在帖子，不允许删除
     */
    public boolean delete(Integer id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 检查分类是否被帖子引用
            ps = conn.prepareStatement("SELECT COUNT(*) FROM t_post WHERE category_id = ?");
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next() && rs.getLong(1) > 0) {
                return false;
            }
            // 无引用，执行删除
            DBUtil.close(rs, ps, conn);
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("DELETE FROM t_category WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("删除分类失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 查询结果集 -> Category 实体映射
     */
    private Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setSort(rs.getInt("sort"));
        c.setCreateTime(rs.getTimestamp("create_time"));
        return c;
    }
}
