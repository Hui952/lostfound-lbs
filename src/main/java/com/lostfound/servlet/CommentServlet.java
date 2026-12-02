package com.lostfound.servlet;

import com.lostfound.dao.CommentDao;
import com.lostfound.entity.Comment;
import com.lostfound.entity.User;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 留言 Servlet
 *
 * 路由映射：/comment/*
 * 参数 action：add（发表留言，需登录）
 */
@WebServlet("/comment/*")
public class CommentServlet extends HttpServlet {

    private final CommentDao commentDao = new CommentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/post/list");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");
        String ctx = request.getContextPath();

        int postId;
        try {
            postId = Integer.parseInt(request.getParameter("postId"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/post/list");
            return;
        }

        String content = request.getParameter("content");
        if (content == null || content.trim().isEmpty()) {
            response.sendRedirect(ctx + "/post/detail?id=" + postId
                    + "&msg=" + URLEncoder.encode("留言内容不能为空", "UTF-8"));
            return;
        }
        if (content.trim().length() > 500) {
            response.sendRedirect(ctx + "/post/detail?id=" + postId
                    + "&msg=" + URLEncoder.encode("留言内容不能超过500字", "UTF-8"));
            return;
        }

        // 保存留言并返回帖子详情
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(user.getId());
        comment.setContent(content.trim());
        commentDao.insert(comment);

        response.sendRedirect(ctx + "/post/detail?id=" + postId + "#comments");
    }
}
