<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 登录页：普通用户与管理员共用。管理员登录后自动跳转后台 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 校园失物招领平台</title>
    <link rel="stylesheet" href="${ctx}/static/css/bootstrap.min.css">
    <style>
        :root { --brand: #2563eb; --brand-dark: #1d4ed8; --line: #e6eaf2; }
        body {
            background: #f4f6fa;
            color: #1e293b;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Microsoft YaHei", sans-serif;
            min-height: 100vh;
        }
        .auth-wrap { max-width: 400px; margin: 0 auto; padding: 64px 16px 40px; }
        .auth-brand { text-align: center; margin-bottom: 22px; }
        .auth-brand .mark {
            width: 46px; height: 46px; border-radius: 13px; background: var(--brand);
            color: #fff; display: inline-flex; align-items: center; justify-content: center;
            font-size: 20px; font-weight: 700; margin-bottom: 10px;
        }
        .auth-brand h5 { font-weight: 650; margin: 0; }
        .auth-brand p { color: #64748b; font-size: 13px; margin: 4px 0 0; }
        .card { border: 1px solid var(--line); border-radius: 16px; box-shadow: 0 8px 24px rgba(15, 23, 42, .06); }
        .card-body { padding: 28px !important; }
        .form-control { border-radius: 8px; padding: 10px 12px; border-color: #dbe2ee; }
        .form-control:focus { border-color: var(--brand); box-shadow: 0 0 0 3px rgba(37, 99, 235, .12); }
        .form-label { font-size: 14px; font-weight: 600; color: #475569; }
        .btn-primary { background: var(--brand); border-color: var(--brand); border-radius: 8px; padding: 10px; }
        .btn-primary:hover { background: var(--brand-dark); border-color: var(--brand-dark); }
        .hint { color: #94a3b8; font-size: 12px; text-align: center; margin-top: 18px; }
    </style>
</head>
<body>
<div class="auth-wrap">
    <div class="auth-brand">
        <span class="mark">找</span>
        <h5>校园失物招领平台</h5>
        <p>基于位置的寻物 / 招领服务</p>
    </div>
    <div class="card">
        <div class="card-body">
            <h6 class="mb-3" style="font-weight:650;">登录账号</h6>
            <c:if test="${not empty param.msg}">
                <div class="alert alert-warning py-2 small">${param.msg}</div>
            </c:if>
            <form action="${ctx}/user/login" method="post">
                <div class="mb-3">
                    <label class="form-label">用户名</label>
                    <input type="text" name="username" class="form-control" required placeholder="请输入用户名">
                </div>
                <div class="mb-3">
                    <label class="form-label">密码</label>
                    <input type="password" name="password" class="form-control" required placeholder="请输入密码">
                </div>
                <%-- 登录后跳转回之前想访问的页面（由登录拦截过滤器生成） --%>
                <input type="hidden" name="redirect" value="${param.redirect}">
                <button type="submit" class="btn btn-primary w-100">登 录</button>
            </form>
            <div class="text-center mt-3">
                <span class="text-muted small">还没有账号？</span>
                <a href="${ctx}/register.jsp" class="small text-decoration-none">立即注册</a>
            </div>
            <div class="alert alert-light border mt-3 mb-0 py-2 small text-muted" style="font-size:12px;">
                管理员账号：admin / admin123
            </div>
        </div>
    </div>
    <div class="hint">Servlet + JDBC + MySQL + Bootstrap</div>
</div>
</body>
</html>
