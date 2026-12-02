package com.lostfound.servlet.admin;

import com.lostfound.dao.CategoryDao;
import com.lostfound.dao.PostDao;
import com.lostfound.entity.Category;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 管理后台：物品分类管理 Servlet
 *
 * 路由映射：/admin/category/*
 * 功能：
 *   list   - 分类列表（附每个分类下的帖子数量）
 *   add    - 新增分类
 *   update - 修改分类名称/排序
 *   delete - 删除分类（该分类下存在帖子时不允许删除）
 */
@WebServlet("/admin/category/*")
public class AdminCategoryServlet extends HttpServlet {

    private final CategoryDao categoryDao = new CategoryDao();
    private final PostDao postDao = new PostDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        if ("list".equals(action)) {
            list(request, response);
        } else if ("delete".equals(action)) {
            delete(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/category/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        if ("add".equals(action)) {
            add(request, response);
        } else if ("update".equals(action)) {
            update(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/category/list");
        }
    }

    /**
     * 分类列表（含帖子数统计）
     */
    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Category> categories = categoryDao.listAll();
        // 获取每个分类下的帖子数（用于前端提示删除限制）
        List<String[]> stats = postDao.countByCategory();
        request.setAttribute("categories", categories);
        request.setAttribute("categoryStats", stats);
        request.getRequestDispatcher("/admin/category_list.jsp").forward(request, response);
    }

    /**
     * 新增分类
     */
    private void add(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        String name = request.getParameter("name");
        String sortStr = request.getParameter("sort");

        if (name == null || name.trim().isEmpty()) {
            response.sendRedirect(ctx + "/admin/category/list?msg=" + URLEncoder.encode("分类名称不能为空", "UTF-8"));
            return;
        }
        int sort = 0;
        try {
            sort = Integer.parseInt(sortStr);
        } catch (NumberFormatException ignored) {
            sort = 0;
        }
        categoryDao.insert(name.trim(), sort);
        response.sendRedirect(ctx + "/admin/category/list?msg=" + URLEncoder.encode("分类添加成功", "UTF-8"));
    }

    /**
     * 修改分类
     */
    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/category/list");
            return;
        }
        String name = request.getParameter("name");
        String sortStr = request.getParameter("sort");

        if (name == null || name.trim().isEmpty()) {
            response.sendRedirect(ctx + "/admin/category/list?msg=" + URLEncoder.encode("分类名称不能为空", "UTF-8"));
            return;
        }
        int sort = 0;
        try {
            sort = Integer.parseInt(sortStr);
        } catch (NumberFormatException ignored) {
            sort = 0;
        }
        categoryDao.update(id, name.trim(), sort);
        response.sendRedirect(ctx + "/admin/category/list?msg=" + URLEncoder.encode("分类修改成功", "UTF-8"));
    }

    /**
     * 删除分类
     */
    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/category/list");
            return;
        }
        boolean success = categoryDao.delete(id);
        if (success) {
            response.sendRedirect(ctx + "/admin/category/list?msg=" + URLEncoder.encode("分类删除成功", "UTF-8"));
        } else {
            response.sendRedirect(ctx + "/admin/category/list?msg="
                    + URLEncoder.encode("该分类下存在帖子，不能删除", "UTF-8"));
        }
    }
}
