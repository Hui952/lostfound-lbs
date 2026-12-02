<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 用户管理页：查看用户、禁用/启用账号
     数据由 /admin/user/list（AdminUserServlet）转发 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:if test="${userList == null}">
    <c:redirect url="${ctx}/admin/user/list"/>
</c:if>
<c:set var="pageTitle" value="用户管理"/>
<%@ include file="_header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="mb-0">用户管理</h5>
    <form class="d-flex gap-2" action="${ctx}/admin/user/list" method="get">
        <input type="text" name="keyword" value="${curKeyword}" class="form-control form-control-sm" placeholder="搜索用户名/昵称">
        <button class="btn btn-sm btn-primary">搜索</button>
    </form>
</div>

<div class="card">
    <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
            <thead style="background:#f7f9fd;">
            <tr>
                <th style="width:60px;">ID</th>
                <th>用户名</th>
                <th>昵称</th>
                <th style="width:130px;">电话</th>
                <th style="width:80px;">角色</th>
                <th style="width:80px;">状态</th>
                <th style="width:150px;">注册时间</th>
                <th style="width:120px;">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${userList}" var="u">
                <tr>
                    <td>${u.id}</td>
                    <td>${u.username}</td>
                    <td>${u.nickname}</td>
                    <td class="small">${u.phone}</td>
                    <td>
                        <c:choose>
                            <c:when test="${u.role == 1}"><span class="pill pill-warn">管理员</span></c:when>
                            <c:otherwise><span class="pill pill-status-0">普通用户</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${u.status == 1}"><span class="pill pill-status-2">正常</span></c:when>
                            <c:otherwise><span class="pill pill-status-0">已禁用</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td class="small text-muted">${u.timeText}</td>
                    <td>
                        <c:if test="${u.role != 1}">
                            <c:choose>
                                <c:when test="${u.status == 1}">
                                    <a href="${ctx}/admin/user/disable?id=${u.id}" class="btn btn-sm btn-outline-warning"
                                       onclick="return confirm('确定禁用该用户吗？禁用后将无法登录。')">禁用</a>
                                </c:when>
                                <c:otherwise>
                                    <a href="${ctx}/admin/user/enable?id=${u.id}" class="btn btn-sm btn-outline-success">启用</a>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                        <c:if test="${u.role == 1}">
                            <span class="text-muted small">-</span>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty userList}">
                <tr><td colspan="8" class="text-center text-muted py-4">没有符合条件的用户</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%-- 分页 --%>
<c:if test="${pageBean.totalPage > 1}">
    <nav class="mt-3">
        <ul class="pagination justify-content-center">
            <li class="page-item ${pageBean.currentPage == 1 ? 'disabled' : ''}">
                <a class="page-link" href="${ctx}/admin/user/list?page=${pageBean.currentPage - 1}&keyword=${curKeyword}">上一页</a>
            </li>
            <c:forEach begin="1" end="${pageBean.totalPage}" var="i">
                <li class="page-item ${i == pageBean.currentPage ? 'active' : ''}">
                    <a class="page-link" href="${ctx}/admin/user/list?page=${i}&keyword=${curKeyword}">${i}</a>
                </li>
            </c:forEach>
            <li class="page-item ${pageBean.currentPage == pageBean.totalPage ? 'disabled' : ''}">
                <a class="page-link" href="${ctx}/admin/user/list?page=${pageBean.currentPage + 1}&keyword=${curKeyword}">下一页</a>
            </li>
        </ul>
    </nav>
</c:if>

<%@ include file="_footer.jsp" %>
