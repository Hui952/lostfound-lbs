<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 管理后台公共头部：顶栏 + 左侧导航，被 admin 目录下页面静态包含 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>管理后台 - ${empty pageTitle ? '校园失物招领平台' : pageTitle}</title>
    <link rel="stylesheet" href="${ctx}/static/css/bootstrap.min.css">
    <style>
        :root { --brand: #2563eb; --brand-dark: #1d4ed8; --line: #e6eaf2; --bg: #f4f6fa; }
        body {
            background-color: var(--bg);
            color: #1e293b;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Microsoft YaHei", sans-serif;
            font-size: 15px;
        }
        .admin-top { background: #1e293b; }
        .sidebar { background: #1e293b; min-height: calc(100vh - 56px); }
        .sidebar .nav-link { color: #cbd5e1; font-size: 14px; border-left: 3px solid transparent; }
        .sidebar .nav-link.active, .sidebar .nav-link:hover { color: #fff; background: rgba(255,255,255,.07); border-left-color: var(--brand); }
        .card { border: 1px solid var(--line); border-radius: 14px; box-shadow: 0 1px 3px rgba(15, 23, 42, .05); }
        .card-header { background: #fff !important; border-bottom: 1px solid var(--line); font-weight: 600; }
        .stat-card .num { font-size: 28px; font-weight: 700; }
        .btn { border-radius: 8px; }
        .btn-primary { background: var(--brand); border-color: var(--brand); }
        .btn-primary:hover { background: var(--brand-dark); border-color: var(--brand-dark); }
        .form-control, .form-select { border-radius: 8px; border-color: #dbe2ee; }
        .form-control:focus, .form-select:focus { border-color: var(--brand); box-shadow: 0 0 0 3px rgba(37, 99, 235, .12); }
        .pill {
            display: inline-flex; align-items: center; padding: 2px 9px; border-radius: 999px;
            font-size: 12px; font-weight: 600; white-space: nowrap;
        }
        .pill-status-0 { background: #f1f5f9; color: #64748b; }
        .pill-warn { background: #fff7e6; color: #b45309; }
        .pill-status-1 { background: #eff4ff; color: #1d4ed8; }
        .pill-status-2 { background: #e7f8f0; color: #047857; }
        .pill-type-lost { background: #fff3e8; color: #c2410c; }
        .pill-type-found { background: #e7f8f0; color: #047857; }
        .pill-cat { background: #f1f5fb; color: #475569; font-weight: 500; }
        .msg-box { white-space: pre-line; }
    </style>
</head>
<body>
<nav class="navbar navbar-dark admin-top">
    <div class="container-fluid px-3">
        <a class="navbar-brand fw-bold" href="${ctx}/admin/stats/index">校园失物招领 · 管理后台</a>
        <div class="d-flex align-items-center text-white">
            <a href="${ctx}/post/list" class="nav-link text-white-50 me-3">返回前台</a>
            <span class="me-3">${sessionScope.loginUser.nickname}</span>
            <a href="${ctx}/user/logout" class="nav-link text-white">退出</a>
        </div>
    </div>
</nav>
<div class="container-fluid">
    <div class="row">
        <div class="col-md-2 p-0 sidebar">
            <ul class="nav flex-column py-3">
                <li class="nav-item"><a class="nav-link ${pageTitle == '数据统计' ? 'active' : ''}" href="${ctx}/admin/stats/index">数据统计</a></li>
                <li class="nav-item"><a class="nav-link ${pageTitle == '帖子管理' ? 'active' : ''}" href="${ctx}/admin/post/list">帖子管理</a></li>
                <li class="nav-item"><a class="nav-link ${pageTitle == '用户管理' ? 'active' : ''}" href="${ctx}/admin/user/list">用户管理</a></li>
                <li class="nav-item"><a class="nav-link ${pageTitle == '分类管理' ? 'active' : ''}" href="${ctx}/admin/category/list">分类管理</a></li>
                <li class="nav-item"><a class="nav-link ${pageTitle == '公告管理' ? 'active' : ''}" href="${ctx}/admin/notice/list">公告管理</a></li>
            </ul>
        </div>
        <div class="col-md-10 p-3">
            <c:if test="${not empty param.msg}">
                <div class="alert alert-info alert-dismissible fade show" role="alert">
                    ${param.msg}
                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                </div>
            </c:if>
