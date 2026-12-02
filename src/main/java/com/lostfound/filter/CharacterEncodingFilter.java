package com.lostfound.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * 全局字符编码过滤器
 *
 * 作用：解决 POST 请求中文乱码问题。
 * 原理：在请求进入 Servlet 之前，统一将请求体的字符编码设置为 UTF-8。
 * 注意：请求体编码必须在读取任何参数之前设置，因此本过滤器映射 /* 全部请求。
 */
public class CharacterEncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 无需初始化
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 设置请求编码为 UTF-8（解决表单中文乱码）
        request.setCharacterEncoding("UTF-8");
        // 设置响应编码为 UTF-8（与 JSP page 指令保持一致）
        response.setCharacterEncoding("UTF-8");
        // 继续执行后续过滤器/目标资源
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // 无需清理
    }
}
