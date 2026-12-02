<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.lostfound.entity.User, com.lostfound.dao.ChatDao, com.lostfound.dao.MessageDao" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 公共头部：全局样式 + 导航栏，被所有页面静态包含（所有视觉调整集中在这里） --%>
<%
    // 导航栏未读角标：私信 + 消息通知（查询失败不影响页面渲染）
    long navChatUnread = 0;
    long navMsgUnread = 0;
    try {
        User navUser = (User) session.getAttribute("loginUser");
        if (navUser != null) {
            navChatUnread = new ChatDao().countUnread(navUser.getId());
            navMsgUnread = new MessageDao().countUnread(navUser.getId());
        }
    } catch (Exception ignored) {
    }
    request.setAttribute("navChatUnread", navChatUnread);
    request.setAttribute("navMsgUnread", navMsgUnread);
%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty pageTitle ? '校园失物招领平台' : pageTitle}</title>
    <%-- Bootstrap 5.3 本地文件（离线可用） --%>
    <link rel="stylesheet" href="${ctx}/static/css/bootstrap.min.css">
    <style>
        /* ===== 设计变量：统一配色与圆角 ===== */
        :root {
            --brand: #2563eb;
            --brand-dark: #1d4ed8;
            --brand-soft: #eff4ff;
            --ink: #1e293b;
            --ink-soft: #475569;
            --muted: #64748b;
            --line: #e6eaf2;
            --bg: #f4f6fa;
            --lost: #f97316;
            --found: #10b981;
        }
        body {
            background: var(--bg);
            color: var(--ink);
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Microsoft YaHei", sans-serif;
            font-size: 15px;
        }
        /* ===== 导航 ===== */
        .app-nav {
            background: #fff;
            border-bottom: 1px solid var(--line);
            box-shadow: 0 1px 2px rgba(15, 23, 42, .04);
            padding: 6px 0;
        }
        .app-nav .navbar-brand { color: var(--ink); font-weight: 600; letter-spacing: .3px; }
        .brand-mark {
            width: 30px; height: 30px; border-radius: 9px; margin-right: 8px;
            background: var(--brand); color: #fff; display: inline-flex;
            align-items: center; justify-content: center; font-size: 15px; font-weight: 700;
        }
        .app-nav .nav-link {
            color: var(--ink-soft); font-size: 14px;
            padding: 6px 12px !important; border-radius: 8px;
        }
        .app-nav .nav-link:hover, .app-nav .nav-link.active { color: var(--brand); background: var(--brand-soft); }
        .app-nav .navbar-toggler { border: 1px solid var(--line); padding: 4px 8px; }
        /* 导航未读角标 */
        .nav-dot {
            display: inline-block; min-width: 16px; height: 16px; line-height: 16px;
            padding: 0 4px; margin-left: 3px; border-radius: 999px;
            background: #ef4444; color: #fff; font-size: 10px; text-align: center; vertical-align: 2px;
        }
        /* ===== 通用容器与卡片 ===== */
        .card {
            border: 1px solid var(--line);
            border-radius: 14px;
            box-shadow: 0 1px 3px rgba(15, 23, 42, .05);
        }
        .card-header { background: #fff !important; border-bottom: 1px solid var(--line); font-weight: 600; }
        .btn { border-radius: 8px; }
        .btn-primary { background: var(--brand); border-color: var(--brand); }
        .btn-primary:hover, .btn-primary:focus { background: var(--brand-dark); border-color: var(--brand-dark); }
        .btn-outline-primary { color: var(--brand); border-color: var(--brand); }
        .btn-outline-primary:hover { background: var(--brand); border-color: var(--brand); }
        .form-control, .form-select { border-radius: 8px; border-color: #dbe2ee; padding: 8px 12px; }
        .form-control:focus, .form-select:focus { border-color: var(--brand); box-shadow: 0 0 0 3px rgba(37, 99, 235, .12); }
        .form-label { font-size: 14px; font-weight: 600; color: var(--ink-soft); margin-bottom: 6px; }
        /* ===== 头像 ===== */
        .avatar-img { width: 32px; height: 32px; border-radius: 50%; object-fit: cover; }
        .avatar-circle {
            width: 32px; height: 32px; border-radius: 50%;
            background: var(--brand); color: #fff; display: inline-flex;
            align-items: center; justify-content: center; font-size: 14px; flex: none;
        }
        .msg-box { white-space: pre-line; }
        .badge-notice { position: absolute; top: 2px; right: 2px; }
        /* ===== 标签 / 胶囊 ===== */
        .pill {
            display: inline-flex; align-items: center; gap: 4px;
            padding: 2px 9px; border-radius: 999px; font-size: 12px; font-weight: 600;
            line-height: 1.6; white-space: nowrap;
        }
        .pill-type-lost { background: #fff3e8; color: #c2410c; }
        .pill-type-found { background: #e7f8f0; color: #047857; }
        .pill-cat { background: #f1f5fb; color: #475569; font-weight: 500; }
        .pill-status-1 { background: var(--brand-soft); color: var(--brand-dark); }
        .pill-status-2 { background: #e7f8f0; color: #047857; }
        .pill-status-0 { background: #f1f5f9; color: var(--muted); }
        /* ===== 分类筛选标签（chips） ===== */
        .cat-chip {
            display: inline-flex; align-items: center; gap: 5px;
            padding: 6px 14px; margin: 0 8px 8px 0;
            border: 1px solid var(--line); border-radius: 999px;
            background: #fff; color: var(--ink-soft); font-size: 14px;
            cursor: pointer; user-select: none; transition: all .15s;
        }
        .cat-chip:hover { border-color: #b9cdf7; color: var(--brand); }
        .cat-chip.active { background: var(--brand); border-color: var(--brand); color: #fff; box-shadow: 0 2px 8px rgba(37, 99, 235, .25); }
        /* ===== 类型切换（寻物/招领） ===== */
        .seg {
            display: inline-flex; background: #fff; border: 1px solid var(--line);
            border-radius: 10px; padding: 3px; gap: 2px;
        }
        .seg-item {
            padding: 5px 16px; border-radius: 8px; font-size: 14px;
            color: var(--ink-soft); cursor: pointer; user-select: none; border: 0; background: transparent;
        }
        .seg-item.active { background: var(--brand); color: #fff; font-weight: 600; }
        /* ===== 列表卡片 ===== */
        .post-card { transition: box-shadow .18s, transform .18s; }
        .post-card:hover { box-shadow: 0 6px 18px rgba(15, 23, 42, .08); transform: translateY(-1px); }
        .post-thumb {
            width: 96px; height: 96px; flex: none; border-radius: 10px;
            background: #eef2f9; color: #94a3b8; overflow: hidden;
            display: flex; align-items: center; justify-content: center; font-size: 26px;
        }
        .post-thumb img { width: 100%; height: 100%; object-fit: cover; }
        .post-title { font-size: 16px; font-weight: 600; color: var(--ink); margin: 2px 0 4px; }
        .post-title:hover { color: var(--brand); }
        .post-desc {
            font-size: 13px; color: var(--muted); margin-bottom: 8px;
            display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
            overflow: hidden; word-break: break-all;
        }
        .post-meta { font-size: 12px; color: #94a3b8; }
        /* ===== 其他常用 ===== */
        .section-title { font-size: 15px; font-weight: 600; margin: 0 0 12px; display: flex; align-items: center; gap: 8px; }
        .section-title::before { content: ""; width: 3px; height: 15px; border-radius: 2px; background: var(--brand); display: inline-block; }
        .empty-state { text-align: center; color: var(--muted); padding: 44px 16px; }
        .empty-state .ico { font-size: 40px; display: block; margin-bottom: 10px; opacity: .7; }
        .stat-num { font-size: 22px; font-weight: 700; color: var(--ink); line-height: 1.2; }
        .stat-label { font-size: 12px; color: var(--muted); }
    </style>
</head>
<body>
<nav class="navbar navbar-expand-lg app-nav sticky-top">
    <div class="container">
        <a class="navbar-brand" href="${ctx}/post/list">
            <span class="brand-mark">找</span>校园失物招领
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMain">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navMain">
            <ul class="navbar-nav me-auto ms-2">
                <li class="nav-item"><a class="nav-link" href="${ctx}/post/list">信息大厅</a></li>
                <c:if test="${not empty sessionScope.loginUser}">
                    <li class="nav-item"><a class="nav-link" href="${ctx}/post/publish">发布信息</a></li>
                </c:if>
                <li class="nav-item"><a class="nav-link" href="${ctx}/notice/list">公告</a></li>
                <c:if test="${not empty sessionScope.loginUser}">
                    <li class="nav-item">
                        <a class="nav-link" href="${ctx}/chat/list">私信<c:if test="${navChatUnread > 0}"><span class="nav-dot">${navChatUnread > 99 ? '99+' : navChatUnread}</span></c:if></a>
                    </li>
                </c:if>
            </ul>
            <ul class="navbar-nav align-items-lg-center">
                <c:choose>
                    <c:when test="${empty sessionScope.loginUser}">
                        <li class="nav-item"><a class="nav-link" href="${ctx}/login.jsp">登录</a></li>
                        <li class="nav-item ms-lg-2"><a class="btn btn-primary btn-sm px-3" href="${ctx}/register.jsp">免费注册</a></li>
                    </c:when>
                    <c:otherwise>
                        <c:if test="${sessionScope.loginUser.role == 1}">
                            <li class="nav-item"><a class="nav-link" href="${ctx}/admin/index.jsp">管理后台</a></li>
                        </c:if>
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle d-flex align-items-center gap-2" href="#" data-bs-toggle="dropdown">
                                <c:choose>
                                    <c:when test="${empty sessionScope.loginUser.avatar}">
                                        <span class="avatar-circle">${fn:substring(sessionScope.loginUser.nickname,0,1)}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <img src="${ctx}${sessionScope.loginUser.avatar}" class="avatar-img" alt="头像">
                                    </c:otherwise>
                                </c:choose>
                                <span class="d-none d-lg-inline">${sessionScope.loginUser.nickname}</span>
                            </a>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li><a class="dropdown-item" href="${ctx}/user/profile">个人中心</a></li>
                                <li><a class="dropdown-item d-flex justify-content-between align-items-center" href="${ctx}/user/messages">消息通知<c:if test="${navMsgUnread > 0}"><span class="nav-dot">${navMsgUnread > 99 ? '99+' : navMsgUnread}</span></c:if></a></li>
                                <li><a class="dropdown-item" href="${ctx}/password.jsp">修改密码</a></li>
                                <li><hr class="dropdown-divider"></li>
                                <li><a class="dropdown-item" href="${ctx}/user/logout">退出登录</a></li>
                            </ul>
                        </li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>
<main class="container pb-4 pt-3">
<%-- 提示信息（msg 参数） --%>
<c:if test="${not empty param.msg}">
    <div class="alert alert-info alert-dismissible fade show" role="alert">
        ${param.msg}
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
</c:if>
