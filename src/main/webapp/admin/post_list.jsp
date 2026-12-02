<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 帖子管理页：审核（通过/驳回）、删除违规帖子
     数据由 /admin/post/list（AdminPostServlet）转发 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:if test="${postList == null}">
    <c:redirect url="${ctx}/admin/post/list"/>
</c:if>
<c:set var="pageTitle" value="帖子管理"/>
<%@ include file="_header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="mb-0">帖子管理</h5>
    <form class="d-flex gap-2" action="${ctx}/admin/post/list" method="get">
        <select name="status" class="form-select form-select-sm" style="width:150px;">
            <option value="-1" ${empty curStatus or curStatus == '-1' ? 'selected' : ''}>全部状态</option>
            <option value="0" ${curStatus == '0' ? 'selected' : ''}>待审核</option>
            <option value="1" ${curStatus == '1' ? 'selected' : ''}>已发布</option>
            <option value="2" ${curStatus == '2' ? 'selected' : ''}>已归还</option>
            <option value="3" ${curStatus == '3' ? 'selected' : ''}>已删除</option>
            <option value="4" ${curStatus == '4' ? 'selected' : ''}>审核不通过</option>
        </select>
        <input type="text" name="keyword" value="${curKeyword}" class="form-control form-control-sm" placeholder="搜索标题">
        <button class="btn btn-sm btn-primary">筛选</button>
    </form>
</div>

<div class="card">
    <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
            <thead style="background:#f7f9fd;">
            <tr>
                <th style="width:60px;">ID</th>
                <th>标题</th>
                <th style="width:80px;">类型</th>
                <th style="width:90px;">分类</th>
                <th style="width:100px;">发布人</th>
                <th style="width:90px;">状态</th>
                <th style="width:150px;">发布时间</th>
                <th style="width:220px;">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${postList}" var="p">
                <tr>
                    <td>${p.id}</td>
                    <td>
                        <a href="${ctx}/post/detail?id=${p.id}" target="_blank" class="text-decoration-none">${p.title}</a>
                        <c:if test="${p.anonymous == 1}"><span class="pill pill-status-0 ms-1">匿名</span></c:if>
                    </td>
                    <td><span class="pill ${p.type == 1 ? 'pill-type-found' : 'pill-type-lost'}">${p.typeText}</span></td>
                    <td class="small">${p.categoryName}</td>
                    <td class="small">${p.displayNickname}</td>
                    <td><span class="pill ${p.status == 1 ? 'pill-status-1' : (p.status == 2 ? 'pill-status-2' : (p.status == 0 ? 'pill-warn' : 'pill-status-0'))}">${p.statusText}</span></td>
                    <td class="small text-muted">${p.timeText}</td>
                    <td>
                        <c:if test="${p.status == 0}">
                            <form action="${ctx}/admin/post/audit" method="post" class="d-inline">
                                <input type="hidden" name="id" value="${p.id}">
                                <input type="hidden" name="result" value="1">
                                <button class="btn btn-sm btn-success">通过</button>
                            </form>
                            <form action="${ctx}/admin/post/audit" method="post" class="d-inline">
                                <input type="hidden" name="id" value="${p.id}">
                                <input type="hidden" name="result" value="4">
                                <button class="btn btn-sm btn-outline-secondary">驳回</button>
                            </form>
                        </c:if>
                        <c:if test="${p.status != 3}">
                            <a href="${ctx}/admin/post/delete?id=${p.id}" class="btn btn-sm btn-outline-danger"
                               onclick="return confirm('确定删除该帖子吗？')">删除</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty postList}">
                <tr><td colspan="8" class="text-center text-muted py-4">没有符合条件的帖子</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%-- 分页 --%>
<c:if test="${pageBean.totalPage > 1}">
    <nav class="mt-3">
        <ul class="pagination justify-content-center">
            <c:set var="bp" value="status=${curStatus}&keyword=${curKeyword}"/>
            <li class="page-item ${pageBean.currentPage == 1 ? 'disabled' : ''}">
                <a class="page-link" href="${ctx}/admin/post/list?page=${pageBean.currentPage - 1}&${bp}">上一页</a>
            </li>
            <c:forEach begin="1" end="${pageBean.totalPage}" var="i">
                <li class="page-item ${i == pageBean.currentPage ? 'active' : ''}">
                    <a class="page-link" href="${ctx}/admin/post/list?page=${i}&${bp}">${i}</a>
                </li>
            </c:forEach>
            <li class="page-item ${pageBean.currentPage == pageBean.totalPage ? 'disabled' : ''}">
                <a class="page-link" href="${ctx}/admin/post/list?page=${pageBean.currentPage + 1}&${bp}">下一页</a>
            </li>
        </ul>
    </nav>
</c:if>

<%@ include file="_footer.jsp" %>
