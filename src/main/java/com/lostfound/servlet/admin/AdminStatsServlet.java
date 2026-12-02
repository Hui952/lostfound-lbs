package com.lostfound.servlet.admin;

import com.lostfound.dao.PostDao;
import com.lostfound.dao.UserDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台：数据统计 Servlet
 *
 * 路由映射：/admin/stats/*
 * 统计内容：
 *   1. 总发布数量（不包含已删除）
 *   2. 待审核数量
 *   3. 成功归还数量
 *   4. 用户总数
 *   5. 各分类帖子分布（简单统计表）
 */
@WebServlet("/admin/stats/*")
public class AdminStatsServlet extends HttpServlet {

    private final PostDao postDao = new PostDao();
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        if (!"index".equals(action)) {
            response.sendRedirect(request.getContextPath() + "/admin/stats/index");
            return;
        }

        // 核心统计数据
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalPosts", postDao.countAll());                    // 总发布数
        stats.put("pendingPosts", postDao.countByStatus(PostDao.STATUS_PENDING));  // 待审核
        stats.put("activePosts", postDao.countByStatus(PostDao.STATUS_ACTIVE));    // 展示中
        stats.put("returnedPosts", postDao.countReturned());           // 成功归还
        stats.put("totalUsers", userDao.count(null));                  // 用户总数

        // 分类分布（用于简单统计表）
        List<String[]> categoryStats = postDao.countByCategory();

        request.setAttribute("stats", stats);
        request.setAttribute("categoryStats", categoryStats);
        request.getRequestDispatcher("/admin/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/admin/stats/index");
    }
}
