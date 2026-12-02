package com.lostfound.servlet;

import com.lostfound.dao.ClaimDao;
import com.lostfound.dao.PostDao;
import com.lostfound.entity.Claim;
import com.lostfound.entity.Post;
import com.lostfound.entity.User;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 认领流程 Servlet
 *
 * 路由映射：/claim/*
 * 参数 action：
 *   apply  - 用户提交认领申请（需登录）
 *   audit  - 发布人审核认领申请（通过/拒绝）
 *
 * 认领流程：
 *   申请人提交申请 -> 发布人收到消息通知 -> 发布人在帖子详情页审核
 *   -> 通过：帖子状态变为"已归还"，通知申请人 -> 拒绝：通知申请人
 */
@WebServlet("/claim/*")
public class ClaimServlet extends HttpServlet {

    private final ClaimDao claimDao = new ClaimDao();
    private final PostDao postDao = new PostDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/post/list");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        if ("apply".equals(action)) {
            apply(request, response);
        } else if ("audit".equals(action)) {
            audit(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/post/list");
        }
    }

    /**
     * 提交认领申请
     */
    private void apply(HttpServletRequest request, HttpServletResponse response)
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

        Post post = postDao.findById(postId);
        if (post == null || post.getStatus() != PostDao.STATUS_ACTIVE) {
            response.sendRedirect(ctx + "/post/detail?id=" + postId
                    + "&msg=" + URLEncoder.encode("该帖子当前不可认领", "UTF-8"));
            return;
        }
        // 不能认领自己发布的帖子
        if (post.getUserId().equals(user.getId())) {
            response.sendRedirect(ctx + "/post/detail?id=" + postId
                    + "&msg=" + URLEncoder.encode("不能认领自己发布的帖子", "UTF-8"));
            return;
        }

        // 组装申请
        Claim claim = new Claim();
        claim.setPostId(postId);
        claim.setApplicantId(user.getId());
        claim.setMessage(request.getParameter("message"));
        claim.setContact(request.getParameter("contact"));

        // 入库 + 通知发布人（事务）
        claimDao.insert(claim, post.getUserId(), post.getTitle());
        response.sendRedirect(ctx + "/post/detail?id=" + postId
                + "&msg=" + URLEncoder.encode("认领申请已提交，请等待发布人审核", "UTF-8"));
    }

    /**
     * 发布人审核认领申请（通过/拒绝）
     */
    private void audit(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");
        String ctx = request.getContextPath();

        int claimId;
        try {
            claimId = Integer.parseInt(request.getParameter("claimId"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/post/list");
            return;
        }
        boolean pass = "1".equals(request.getParameter("pass"));

        Claim claim = claimDao.findById(claimId);
        if (claim == null) {
            response.sendRedirect(ctx + "/post/list");
            return;
        }
        // 校验：只有帖子发布人才能审核
        Post post = postDao.findById(claim.getPostId());
        if (post == null || !post.getUserId().equals(user.getId())) {
            response.sendRedirect(ctx + "/post/detail?id=" + claim.getPostId()
                    + "&msg=" + URLEncoder.encode("只有发布人可以审核认领申请", "UTF-8"));
            return;
        }
        // 只能审核一次（已处理的申请不能再操作）
        if (claim.getStatus() != 0) {
            response.sendRedirect(ctx + "/post/detail?id=" + claim.getPostId()
                    + "&msg=" + URLEncoder.encode("该申请已处理过", "UTF-8"));
            return;
        }

        if (pass) {
            // 通过：申请置为已通过，帖子置为已归还，通知申请人（事务）
            claimDao.auditApprove(claimId, claim.getApplicantId(), post.getTitle());
            response.sendRedirect(ctx + "/post/detail?id=" + claim.getPostId()
                    + "&msg=" + URLEncoder.encode("已确认归还，帖子状态更新为已归还", "UTF-8"));
        } else {
            // 拒绝：申请置为已拒绝，通知申请人（事务）
            claimDao.auditReject(claimId, claim.getApplicantId(), post.getTitle());
            response.sendRedirect(ctx + "/post/detail?id=" + claim.getPostId()
                    + "&msg=" + URLEncoder.encode("已拒绝该认领申请", "UTF-8"));
        }
    }
}
