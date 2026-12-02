package com.lostfound.filter;

import com.lostfound.entity.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 管理员权限过滤器
 *
 * 拦截范围（web.xml 中配置）：/admin/* （管理后台的全部 Servlet 与页面）
 *
 * 规则：必须是已登录且 role=1（管理员）的用户才能访问后台，
 *       否则跳转到登录页。
 *
 * 说明：管理员也通过用户端 login.jsp 登录，登录成功后
 *       后台首页地址为 /admin/index.jsp。
 */
public class AdminFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 检查登录状态与角色
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("loginUser");

        if (user != null && user.getRole() != null && user.getRole() == 1) {
            // 管理员：放行
            chain.doFilter(request, response);
            return;
        }

        // 非管理员：跳转到登录页并提示
        resp.sendRedirect(req.getContextPath() + "/login.jsp?msg=需要管理员账号登录后台");
    }

    @Override
    public void destroy() {
        // 无需清理
    }
}
