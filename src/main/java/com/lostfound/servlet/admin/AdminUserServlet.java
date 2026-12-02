package com.lostfound.servlet.admin;

import com.lostfound.dao.UserDao;
import com.lostfound.entity.User;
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
 * 管理后台：用户管理 Servlet
 *
 * 路由映射：/admin/user/*
 * 功能：
 *   list    - 分页查看用户（支持用户名/昵称关键词搜索）
 *   disable - 禁用用户账号（被禁用后无法登录）
 *   enable  - 启用用户账号
 *
 * 安全：不能禁用管理员自己（admin），避免把自己锁在后台外。
 */
@WebServlet("/admin/user/*")
public class AdminUserServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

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
            case "disable":
                changeStatus(request, response, 0);
                break;
            case "enable":
                changeStatus(request, response, 1);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/user/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/admin/user/list");
    }

    /**
     * 用户列表（分页 + 关键词）
     */
    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String pageStr = request.getParameter("page");

        int page = 1;
        try {
            page = Integer.parseInt(pageStr);
        } catch (NumberFormatException ignored) {
        }
        PageBean<User> pageBean = new PageBean<>();
        pageBean.setCurrentPage(page);
        pageBean.setPageSize(10);

        pageBean.setTotalCount(userDao.count(keyword));
        pageBean.calcTotalPage();
        List<User> userList = userDao.findPage(keyword, pageBean.getOffset(), pageBean.getPageSize());

        request.setAttribute("userList", userList);
        request.setAttribute("pageBean", pageBean);
        request.setAttribute("curKeyword", keyword == null ? "" : keyword);
        request.getRequestDispatcher("/admin/user_list.jsp").forward(request, response);
    }

    /**
     * 修改用户状态：0禁用 1启用
     */
    private void changeStatus(HttpServletRequest request, HttpServletResponse response,
                              int targetStatus) throws IOException {
        String ctx = request.getContextPath();
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/admin/user/list");
            return;
        }

        User user = userDao.findById(id);
        if (user == null) {
            response.sendRedirect(ctx + "/admin/user/list");
            return;
        }
        // 不能操作管理员自己
        if (user.getRole() != null && user.getRole() == 1) {
            response.sendRedirect(ctx + "/admin/user/list?msg="
                    + URLEncoder.encode("不能禁用管理员账号", "UTF-8"));
            return;
        }

        userDao.updateStatus(id, targetStatus);
        String tip = targetStatus == 0 ? "用户已禁用" : "用户已启用";
        response.sendRedirect(ctx + "/admin/user/list?msg=" + URLEncoder.encode(tip, "UTF-8"));
    }
}
