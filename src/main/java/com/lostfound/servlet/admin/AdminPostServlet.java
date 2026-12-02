package com.lostfound.servlet.admin;

import com.lostfound.dao.MessageDao;
import com.lostfound.dao.PostDao;
import com.lostfound.entity.Post;
import com.lostfound.util.PageBean;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 管理后台：帖子管理 Servlet
 *
 * 路由映射：/admin/post/*
 * 功能：
 *   list   - 分页查看帖子（按状态筛选：待审核/已发布/已归还/已删除/全部）
 *   audit  - 帖子审核：通过(status=1) / 驳回(status=4)，并通知发布人
 *   delete - 删除违规帖子（逻辑删除 status=3）
 */
@WebServlet("/admin/post/*")
public class AdminPostServlet extends HttpServlet {

    private final PostDao postDao = new PostDao();
    private final MessageDao messageDao = new MessageDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        switch (action) {
            case "list":
                list(request, response);
                break;
            case "delete":
                delete(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/post/list");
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
        if ("audit".equals(action)) {
            audit(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/admin/post/list");
        }
    }

    /**
     * 帖子列表（可按状态筛选 + 关键词搜索 + 分页）
     */
    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statusStr = request.getParameter("status");
        String keyword = request.getParameter("keyword");
        String pageStr = request.getParameter("page");

        // 状态：空=全部；0待审核 1已发布 2已归还 3已删除 4驳回
        Integer status = null;
        if (statusStr != null && !statusStr.isEmpty() && !"-1".equals(statusStr)) {
            status = Integer.parseInt(statusStr);
        }

        int page = 1;
        try {
            page = Integer.parseInt(pageStr);
        } catch (NumberFormatException ignored) {
        }
        PageBean<Post> pageBean = new PageBean<>();
        pageBean.setCurrentPage(page);
        pageBean.setPageSize(10);

        // 管理端查询：status 传具体值（null 表示全部状态），keyword 过滤标题
        pageBean.setTotalCount(postDao.count(null, null, keyword, status));
        pageBean.calcTotalPage();
        List<Post> postList = postDao.findPage(null, null, keyword, "time_desc",
                null, null, status, pageBean.getOffset(), pageBean.getPageSize());

        request.setAttribute("postList", postList);
        request.setAttribute("pageBean", pageBean);
        request.setAttribute("curStatus", statusStr == null ? "" : statusStr);
        request.setAttribute("curKeyword", keyword == null ? "" : keyword);
        request.getRequestDispatcher("/admin/post_list.jsp").forward(request, response);
    }

    /**
     * 审核帖子：result=1 通过；result=4 驳回；同时给发布人发消息
     */
    private void audit(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/post/list");
            return;
        }
        int result;
        try {
            result = Integer.parseInt(request.getParameter("result"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/post/list");
            return;
        }
        if (result != PostDao.STATUS_ACTIVE && result != PostDao.STATUS_REJECTED) {
            response.sendRedirect(ctx + "/admin/post/list");
            return;
        }

        Post post = postDao.findById(id);
        if (post == null) {
            response.sendRedirect(ctx + "/admin/post/list");
            return;
        }

        // 更新帖子状态
        postDao.updateStatus(id, result);
        // 通知发布人审核结果
        if (result == PostDao.STATUS_ACTIVE) {
            messageDao.insert(post.getUserId(), "audit", "帖子审核通过",
                    "您发布的帖子《" + post.getTitle() + "》已审核通过，现已公开展示。", post.getId());
        } else {
            messageDao.insert(post.getUserId(), "audit", "帖子审核未通过",
                    "您发布的帖子《" + post.getTitle() + "》未通过审核，请修改后重新发布。", post.getId());
        }
        response.sendRedirect(ctx + "/admin/post/list?status=0&msg="
                + URLEncoder.encode(result == PostDao.STATUS_ACTIVE ? "审核已通过" : "已驳回", "UTF-8"));
    }

    /**
     * 删除违规帖子（逻辑删除）
     */
    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String ctx = request.getContextPath();
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/post/list");
            return;
        }
        postDao.updateStatus(id, PostDao.STATUS_DELETED);
        response.sendRedirect(ctx + "/admin/post/list?msg=" + URLEncoder.encode("帖子已删除", "UTF-8"));
    }
}
