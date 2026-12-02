<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 数据统计页：总发布数 / 成功归还数 / 用户数 / 分类分布
     数据由 /admin/stats/index（AdminStatsServlet）转发；直接访问时自动跳转 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:if test="${stats == null}">
    <c:redirect url="${ctx}/admin/stats/index"/>
</c:if>
<c:set var="pageTitle" value="数据统计"/>
<%@ include file="_header.jsp" %>

<h5 class="mb-3">平台数据概览</h5>

<div class="row g-3 mb-4">
    <div class="col-md-3">
        <div class="card stat-card">
            <div class="card-body">
                <div class="text-muted small">总发布数量</div>
                <div class="num text-primary">${stats.totalPosts}</div>
                <div class="text-muted" style="font-size:12px;">累计发布（不含已删除）</div>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card">
            <div class="card-body">
                <div class="text-muted small">待审核</div>
                <div class="num text-warning">${stats.pendingPosts}</div>
                <div class="text-muted" style="font-size:12px;">等待管理员审核</div>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card">
            <div class="card-body">
                <div class="text-muted small">成功归还</div>
                <div class="num text-success">${stats.returnedPosts}</div>
                <div class="text-muted" style="font-size:12px;">已完成认领归还</div>
            </div>
        </div>
    </div>
    <div class="col-md-3">
        <div class="card stat-card">
            <div class="card-body">
                <div class="text-muted small">注册用户</div>
                <div class="num" style="color:#2563eb;">${stats.totalUsers}</div>
                <div class="text-muted" style="font-size:12px;">平台注册用户数</div>
            </div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header bg-white fw-bold">各分类发布数量分布</div>
    <div class="card-body p-0">
        <table class="table table-hover mb-0">
            <thead class="table-light">
            <tr><th style="width:200px;">分类名称</th><th>帖子数量</th><th style="width:300px;">占比</th></tr>
            </thead>
            <tbody>
            <c:forEach items="${categoryStats}" var="row" varStatus="st">
                <c:set var="cnt" value="${row[1]}"/>
                <c:set var="pct" value="${stats.totalPosts > 0 ? cnt * 100.0 / stats.totalPosts : 0}"/>
                <tr>
                    <td>${row[0]}</td>
                    <td>${cnt}</td>
                    <td>
                        <div class="progress" style="height:16px;">
                            <div class="progress-bar" style="width:${pct}%;">${pct >= 1 ? pct : 0}%</div>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty categoryStats}">
                <tr><td colspan="3" class="text-center text-muted">暂无分类数据</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="_footer.jsp" %>
