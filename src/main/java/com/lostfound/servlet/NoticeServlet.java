package com.lostfound.servlet;

import com.lostfound.dao.NoticeDao;
import com.lostfound.entity.Notice;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.ServletException;
import java.io.IOException;

/**
 * 公告 Servlet
 *
 * 路由映射：/notice/*
 * 参数 action：list（公告列表）
 * 说明：公告对游客开放，无需登录。
 */
@WebServlet("/notice/*")
public class NoticeServlet extends HttpServlet {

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
            request.setAttribute("notices", noticeDao.listAll());
            request.getRequestDispatcher("/notices.jsp").forward(request, response);
        } else {
            // 首页展示最新一条公告（无参数访问时）
            Notice latest = noticeDao.findLatest();
            request.setAttribute("notices", noticeDao.listAll());
            request.getRequestDispatcher("/notices.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/notice/list");
    }
}
