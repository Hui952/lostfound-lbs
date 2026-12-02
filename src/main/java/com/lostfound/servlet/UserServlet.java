package com.lostfound.servlet;

import com.lostfound.dao.CommentDao;
import com.lostfound.dao.FavoriteDao;
import com.lostfound.dao.MessageDao;
import com.lostfound.dao.PostDao;
import com.lostfound.dao.UserDao;
import com.lostfound.entity.Comment;
import com.lostfound.entity.Favorite;
import com.lostfound.entity.Post;
import com.lostfound.entity.User;
import com.lostfound.util.PageBean;
import com.lostfound.util.PasswordUtil;
import com.lostfound.util.UploadUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 用户 Servlet：注册、登录、退出、修改资料、修改密码、消息通知
 *
 * 路由映射：/user/*
 * 通过参数 action 区分具体操作：
 *   login/register/logout/updateProfile/updatePassword/messages
 */
@WebServlet("/user/*")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 8 * 1024 * 1024)
public class UserServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();
    private final MessageDao messageDao = new MessageDao();
    private final PostDao postDao = new PostDao();
    private final FavoriteDao favoriteDao = new FavoriteDao();
    private final CommentDao commentDao = new CommentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        switch (action) {
            case "logout":
                logout(request, response);
                break;
            case "messages":
                messages(request, response);
                break;
            case "profile":
                profile(request, response);
                break;
            default:
                // 未知操作，回到首页
                response.sendRedirect(request.getContextPath() + "/post/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        switch (action) {
            case "login":
                login(request, response);
                break;
            case "register":
                register(request, response);
                break;
            case "updateProfile":
                updateProfile(request, response);
                break;
            case "updatePassword":
                updatePassword(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/post/list");
        }
    }

    /* ==================== 登录 ==================== */

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String redirect = request.getParameter("redirect");

        // 简单参数校验
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=" + URLEncoder.encode("请输入用户名和密码", "UTF-8"));
            return;
        }

        User user = userDao.findByUsername(username.trim());
        if (user == null || !user.getPassword().equals(PasswordUtil.md5(password))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=" + URLEncoder.encode("用户名或密码错误", "UTF-8"));
            return;
        }
        // 检查账号是否被禁用
        if (user.getStatus() != null && user.getStatus() == 0) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=" + URLEncoder.encode("账号已被禁用，请联系管理员", "UTF-8"));
            return;
        }

        // 登录成功：用户信息存入 Session
        HttpSession session = request.getSession();
        session.setAttribute("loginUser", user);
        session.setMaxInactiveInterval(30 * 60); // 30分钟

        if (user.getRole() != null && user.getRole() == 1) {
            // 管理员跳转到后台首页（数据由 /admin/stats/index 加载）
            response.sendRedirect(request.getContextPath() + "/admin/stats/index");
        } else if (redirect != null && !redirect.isEmpty()) {
            // 登录前想要访问的页面（防 Open Redirect：只允许站内相对路径）
            if (redirect.startsWith(request.getContextPath())) {
                response.sendRedirect(redirect);
            } else {
                response.sendRedirect(request.getContextPath() + "/post/list");
            }
        } else {
            response.sendRedirect(request.getContextPath() + "/post/list");
        }
    }

    /* ==================== 注册 ==================== */

    private void register(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirmPassword");
        String nickname = request.getParameter("nickname");
        String phone = request.getParameter("phone");

        String ctx = request.getContextPath();
        // 1. 参数校验
        if (username == null || username.trim().length() < 3) {
            response.sendRedirect(ctx + "/register.jsp?msg=" + URLEncoder.encode("用户名至少3个字符", "UTF-8"));
            return;
        }
        if (password == null || password.length() < 6) {
            response.sendRedirect(ctx + "/register.jsp?msg=" + URLEncoder.encode("密码至少6位", "UTF-8"));
            return;
        }
        if (!password.equals(confirm)) {
            response.sendRedirect(ctx + "/register.jsp?msg=" + URLEncoder.encode("两次输入的密码不一致", "UTF-8"));
            return;
        }
        if (nickname == null || nickname.trim().isEmpty()) {
            response.sendRedirect(ctx + "/register.jsp?msg=" + URLEncoder.encode("请填写昵称", "UTF-8"));
            return;
        }

        // 2. 用户名查重
        if (userDao.findByUsername(username.trim()) != null) {
            response.sendRedirect(ctx + "/register.jsp?msg=" + URLEncoder.encode("用户名已存在", "UTF-8"));
            return;
        }

        // 3. 插入新用户（密码 MD5 加密）
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(PasswordUtil.md5(password));
        user.setNickname(nickname.trim());
        user.setPhone(phone == null ? "" : phone.trim());
        userDao.insert(user);

        // 4. 注册成功跳转登录页
        response.sendRedirect(ctx + "/login.jsp?msg=" + URLEncoder.encode("注册成功，请登录", "UTF-8"));
    }

    /* ==================== 退出登录 ==================== */

    private void logout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // 销毁会话
        }
        response.sendRedirect(request.getContextPath() + "/post/list");
    }

    /* ==================== 修改个人资料（昵称/头像/电话） ==================== */

    private void updateProfile(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");

        String nickname = request.getParameter("nickname");
        String phone = request.getParameter("phone");
        String ctx = request.getContextPath();

        if (nickname == null || nickname.trim().isEmpty()) {
            response.sendRedirect(ctx + "/user/profile?msg=" + URLEncoder.encode("昵称不能为空", "UTF-8"));
            return;
        }

        // 处理头像上传（可选，不选择则保持原头像）
        String avatar = user.getAvatar();
        try {
            Part part = request.getPart("avatar");
            String newAvatar = UploadUtil.saveImage(part);
            if (newAvatar != null) {
                avatar = newAvatar;
                // 删除旧头像文件（保留默认头像为空的情况）
                if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
                    UploadUtil.deleteImage(user.getAvatar());
                }
            }
        } catch (IllegalArgumentException e) {
            response.sendRedirect(ctx + "/user/profile?msg=" + URLEncoder.encode(e.getMessage(), "UTF-8"));
            return;
        }

        userDao.updateProfile(user.getId(), nickname.trim(), avatar, phone);
        // 同步更新 Session 中的用户信息
        user.setNickname(nickname.trim());
        user.setAvatar(avatar);
        user.setPhone(phone == null ? "" : phone);
        session.setAttribute("loginUser", user);

        response.sendRedirect(ctx + "/user/profile?msg=" + URLEncoder.encode("资料修改成功", "UTF-8"));
    }

    /* ==================== 修改密码 ==================== */

    private void updatePassword(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");
        String ctx = request.getContextPath();

        String oldPwd = request.getParameter("oldPassword");
        String newPwd = request.getParameter("newPassword");
        String confirm = request.getParameter("confirmPassword");

        // 校验旧密码
        if (!user.getPassword().equals(PasswordUtil.md5(oldPwd))) {
            response.sendRedirect(ctx + "/password.jsp?msg=" + URLEncoder.encode("旧密码不正确", "UTF-8"));
            return;
        }
        if (newPwd == null || newPwd.length() < 6) {
            response.sendRedirect(ctx + "/password.jsp?msg=" + URLEncoder.encode("新密码至少6位", "UTF-8"));
            return;
        }
        if (!newPwd.equals(confirm)) {
            response.sendRedirect(ctx + "/password.jsp?msg=" + URLEncoder.encode("两次输入的新密码不一致", "UTF-8"));
            return;
        }

        userDao.updatePassword(user.getId(), PasswordUtil.md5(newPwd));
        // 修改密码后要求重新登录
        session.invalidate();
        response.sendRedirect(ctx + "/login.jsp?msg=" + URLEncoder.encode("密码修改成功，请重新登录", "UTF-8"));
    }

    /* ==================== 个人中心（我的发布/收藏/留言） ==================== */

    private void profile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");

        // 当前选中的页签：posts / favorites / comments
        String tab = request.getParameter("tab");
        if (tab == null || tab.isEmpty()) {
            tab = "posts";
        }
        // 页码
        int page = 1;
        try {
            page = Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException ignored) {
        }

        PageBean<Post> postPage = new PageBean<>();
        postPage.setCurrentPage(page);
        postPage.setPageSize(10);
        postPage.setTotalCount(postDao.countByUser(user.getId()));
        postPage.calcTotalPage();
        postPage.setList(postDao.findByUser(user.getId(), postPage.getOffset(), postPage.getPageSize()));

        PageBean<Favorite> favPage = new PageBean<>();
        favPage.setCurrentPage(page);
        favPage.setPageSize(10);
        favPage.setTotalCount(favoriteDao.countByUser(user.getId()));
        favPage.calcTotalPage();
        favPage.setList(favoriteDao.findByUser(user.getId(), favPage.getOffset(), favPage.getPageSize()));

        PageBean<Comment> commentPage = new PageBean<>();
        commentPage.setCurrentPage(page);
        commentPage.setPageSize(10);
        commentPage.setTotalCount(commentDao.countByUser(user.getId()));
        commentPage.calcTotalPage();
        commentPage.setList(commentDao.findByUser(user.getId(), commentPage.getOffset(), commentPage.getPageSize()));

        request.setAttribute("tab", tab);
        request.setAttribute("myPosts", postPage);
        request.setAttribute("myFavorites", favPage);
        request.setAttribute("myComments", commentPage);
        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }

    /* ==================== 消息通知 ==================== */

    private void messages(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");

        // 查询消息列表，并将全部消息标记为已读
        request.setAttribute("messages", messageDao.findByUser(user.getId()));
        messageDao.markAllRead(user.getId());
        request.getRequestDispatcher("/messages.jsp").forward(request, response);
    }
}
