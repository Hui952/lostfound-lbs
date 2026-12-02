package com.lostfound.servlet;

import com.lostfound.dao.ChatDao;
import com.lostfound.dao.PostDao;
import com.lostfound.dao.UserDao;
import com.lostfound.entity.ChatMessage;
import com.lostfound.entity.Post;
import com.lostfound.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

/**
 * 私信功能 Servlet，映射路径 /chat/*
 *
 * 支持的地址：
 *   GET  /chat/list                我的私信（会话列表）
 *   GET  /chat/view?with=用户ID     与某人的对话页
 *   POST /chat/send                发送私信（参数：with、content、postId 可空）
 *
 * 说明：未登录请求由 web.xml 中配置的 LoginFilter 拦截跳转登录页。
 */
@WebServlet("/chat/*")
public class ChatServlet extends HttpServlet {

    private final ChatDao chatDao = new ChatDao();
    private final UserDao userDao = new UserDao();
    private final PostDao postDao = new PostDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        action = (action == null) ? "" : action.replace("/", "");
        switch (action) {
            case "view":
                view(request, response);
                break;
            case "list":
            case "":
                list(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/chat/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        action = (action == null) ? "" : action.replace("/", "");
        if ("send".equals(action)) {
            send(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/chat/list");
        }
    }

    /* ==================== 会话列表 ==================== */

    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User loginUser = currentUser(request);
        List<Map<String, Object>> conversations = chatDao.listConversations(loginUser.getId());
        request.setAttribute("conversations", conversations);
        request.getRequestDispatcher("/chat_list.jsp").forward(request, response);
    }

    /* ==================== 对话页 ==================== */

    private void view(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        User loginUser = currentUser(request);
        String ctx = request.getContextPath();

        Integer otherId = parseInt(request.getParameter("with"));
        if (otherId == null) {
            response.sendRedirect(ctx + "/chat/list");
            return;
        }
        if (otherId.equals(loginUser.getId())) {
            response.sendRedirect(ctx + "/chat/list?msg="
                    + URLEncoder.encode("不能给自己发私信", "UTF-8"));
            return;
        }
        User other = userDao.findById(otherId);
        if (other == null) {
            response.sendRedirect(ctx + "/chat/list?msg="
                    + URLEncoder.encode("对方用户不存在", "UTF-8"));
            return;
        }

        // 进入对话即把对方发来的消息标记为已读
        chatDao.markRead(loginUser.getId(), otherId);
        List<ChatMessage> chatMessages = chatDao.listMessages(loginUser.getId(), otherId);

        // 可选：从帖子详情点“私信 TA”进来时，顶部显示来源帖子
        Integer postId = parseInt(request.getParameter("postId"));
        if (postId != null) {
            Post post = postDao.findById(postId);
            if (post != null && post.getStatus() != null && post.getStatus() != PostDao.STATUS_DELETED) {
                request.setAttribute("sourcePost", post);
            }
        }

        request.setAttribute("other", other);
        request.setAttribute("chatMessages", chatMessages);
        request.getRequestDispatcher("/chat.jsp").forward(request, response);
    }

    /* ==================== 发送私信 ==================== */

    private void send(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User loginUser = currentUser(request);
        String ctx = request.getContextPath();

        Integer otherId = parseInt(request.getParameter("with"));
        String content = request.getParameter("content");
        Integer postId = parseInt(request.getParameter("postId"));

        if (otherId == null) {
            response.sendRedirect(ctx + "/chat/list");
            return;
        }
        if (otherId.equals(loginUser.getId())) {
            response.sendRedirect(ctx + "/chat/list?msg="
                    + URLEncoder.encode("不能给自己发私信", "UTF-8"));
            return;
        }
        if (content == null || content.trim().isEmpty()) {
            response.sendRedirect(ctx + "/chat/view?with=" + otherId + "&msg="
                    + URLEncoder.encode("请输入私信内容", "UTF-8"));
            return;
        }
        if (content.length() > 500) {
            content = content.substring(0, 500);
        }
        chatDao.send(loginUser.getId(), otherId, postId, content.trim());
        // 带上来源帖子，返回对话页时仍显示“关于帖子”卡片
        String back = ctx + "/chat/view?with=" + otherId
                + (postId != null ? "&postId=" + postId : "");
        response.sendRedirect(back);
    }

    /* ==================== 工具方法 ==================== */

    private User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession();
        return (User) session.getAttribute("loginUser");
    }

    private Integer parseInt(String s) {
        try {
            return (s == null || s.isEmpty()) ? null : Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
