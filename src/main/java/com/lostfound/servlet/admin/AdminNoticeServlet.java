package com.lostfound.servlet.admin;

import com.lostfound.dao.NoticeDao;
import com.lostfound.entity.Notice;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 管理后台：公告管理 Servlet
 *
 * 路由映射：/admin/notice/*
 * 功能：
 *   list   - 公告列表
 *   add    - 发布新公告
 *   update - 编辑公告
 *   delete - 删除公告
 */
@WebServlet("/admin/notice/*")
public class AdminNoticeServlet extends HttpServlet {

    private final NoticeDao noticeDao = new NoticeDao();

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
            response.sendRedirect(request.getContextPath() + "/admin/notice/list");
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
            response.sendRedirect(request.getContextPath() + "/admin/notice/list");
        }
    }

    /**
     * 公告列表
     */
    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Notice> notices = noticeDao.listAll();
        request.setAttribute("notices", notices);
        request.getRequestDispatcher("/admin/notice_list.jsp").forward(request, response);
    }

    /**
     * 发布公告
     */
    private void add(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        String title = request.getParameter("title");
        String content = request.getParameter("content");

        if (title == null || title.trim().isEmpty()) {
            response.sendRedirect(ctx + "/admin/notice/list?msg=" + URLEncoder.encode("公告标题不能为空", "UTF-8"));
            return;
        }
        noticeDao.insert(title.trim(), content == null ? "" : content);
        response.sendRedirect(ctx + "/admin/notice/list?msg=" + URLEncoder.encode("公告发布成功", "UTF-8"));
    }

    /**
     * 编辑公告
     */
    private void update(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/notice/list");
            return;
        }
        String title = request.getParameter("title");
        String content = request.getParameter("content");

        if (title == null || title.trim().isEmpty()) {
            response.sendRedirect(ctx + "/admin/notice/list?msg=" + URLEncoder.encode("公告标题不能为空", "UTF-8"));
            return;
        }
        noticeDao.update(id, title.trim(), content == null ? "" : content);
        response.sendRedirect(ctx + "/admin/notice/list?msg=" + URLEncoder.encode("公告修改成功", "UTF-8"));
    }

    /**
     * 删除公告
     */
    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/notice/list");
            return;
        }
        noticeDao.delete(id);
        response.sendRedirect(ctx + "/admin/notice/list?msg=" + URLEncoder.encode("公告删除成功", "UTF-8"));
    }
}
