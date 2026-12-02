<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 注册页 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册 - 校园失物招领平台</title>
    <link rel="stylesheet" href="${ctx}/static/css/bootstrap.min.css">
    <style>
        :root { --brand: #2563eb; --brand-dark: #1d4ed8; --line: #e6eaf2; }
        body {
            background: #f4f6fa;
            color: #1e293b;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Microsoft YaHei", sans-serif;
            min-height: 100vh;
        }
        .auth-wrap { max-width: 460px; margin: 0 auto; padding: 48px 16px 40px; }
        .auth-brand { text-align: center; margin-bottom: 20px; }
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
        .form-text { font-size: 12px; color: #94a3b8; }
        .btn-primary { background: var(--brand); border-color: var(--brand); border-radius: 8px; padding: 10px; }
        .btn-primary:hover { background: var(--brand-dark); border-color: var(--brand-dark); }
    </style>
</head>
<body>
<div class="auth-wrap">
    <div class="auth-brand">
        <span class="mark">找</span>
        <h5>注册新账号</h5>
        <p>注册后即可发布与认领物品</p>
    </div>
    <div class="card">
        <div class="card-body">
            <c:if test="${not empty param.msg}">
                <div class="alert alert-warning py-2 small">${param.msg}</div>
            </c:if>
            <form action="${ctx}/user/register" method="post" onsubmit="return checkForm()">
                <div class="mb-3">
                    <label class="form-label">用户名 <span class="text-danger">*</span></label>
                    <input type="text" name="username" id="username" class="form-control" required
                           placeholder="3-20个字符，用于登录" minlength="3" maxlength="20">
                    <div class="form-text">登录账号，注册后不可修改</div>
                </div>
                <div class="mb-3">
                    <label class="form-label">昵称 <span class="text-danger">*</span></label>
                    <input type="text" name="nickname" id="nickname" class="form-control" required
                           placeholder="页面展示的名称" maxlength="20">
                </div>
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="form-label">密码 <span class="text-danger">*</span></label>
                        <input type="password" name="password" id="password" class="form-control" required
                               placeholder="至少6位" minlength="6">
                    </div>
                    <div class="col-6">
                        <label class="form-label">确认密码 <span class="text-danger">*</span></label>
                        <input type="password" name="confirmPassword" id="confirmPassword" class="form-control" required
                               placeholder="再次输入">
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label">联系电话</label>
                    <input type="text" name="phone" class="form-control" placeholder="选填，方便失主联系你">
                </div>
                <button type="submit" class="btn btn-primary w-100">注 册</button>
            </form>
            <div class="text-center mt-3">
                <span class="text-muted small">已有账号？</span>
                <a href="${ctx}/login.jsp" class="small text-decoration-none">去登录</a>
            </div>
        </div>
    </div>
</div>
<script>
    // 前端校验：两次密码一致
    function checkForm() {
        var pwd = document.getElementById("password").value;
        var confirm = document.getElementById("confirmPassword").value;
        if (pwd !== confirm) {
            alert("两次输入的密码不一致");
            return false;
        }
        return true;
    }
</script>
</body>
</html>
