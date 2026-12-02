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
 * 登录拦截过滤器
 *
 * 拦截范围（web.xml 中配置）：
 *   /user/*         用户相关操作
 *   /post/publish   发布帖子
 *   /post/delete    删除帖子
 *   /post/favorite  收藏/取消收藏
 *   /claim/*        认领申请相关
 *   /comment/*      留言相关
 *   /messages.jsp   消息页面
 *
 * 放行规则：
 *   - 登录、注册接口（/user/login、/user/register）不拦截；
 *   - 其他被拦截路径必须已登录（session 中存在 loginUser），否则跳转到登录页。
 */
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 获取请求的 Servlet 前缀与剩余路径
        // 说明：对 /user/* 这样的前缀映射，getServletPath() 返回 "/user"，
        //       getPathInfo() 返回剩余部分（如 "/login"、"/register"）。
        String servletPath = req.getServletPath();
        String pathInfo = req.getPathInfo();

        // 登录、注册接口放行（/user/login、/user/register）
        if ("/user".equals(servletPath)
                && ("/login".equals(pathInfo) || "/register".equals(pathInfo))) {
            chain.doFilter(request, response);
            return;
        }

        // 检查登录状态
        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("loginUser");
        if (user != null) {
            chain.doFilter(request, response);
            return;
        }

        // 未登录：跳转到登录页，并携带来源地址，登录后可跳回
        String from = req.getRequestURI();
        if (req.getQueryString() != null) {
            from += "?" + req.getQueryString();
        }
        resp.sendRedirect(req.getContextPath() + "/login.jsp?msg=请先登录&redirect=" + java.net.URLEncoder.encode(from, "UTF-8"));
    }

    @Override
    public void destroy() {
        // 无需清理
    }
}
