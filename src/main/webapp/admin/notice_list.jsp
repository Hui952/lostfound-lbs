<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 公告管理页：发布、编辑、删除公告
     数据由 /admin/notice/list（AdminNoticeServlet）转发 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:if test="${notices == null}">
    <c:redirect url="${ctx}/admin/notice/list"/>
</c:if>
<c:set var="pageTitle" value="公告管理"/>
<%@ include file="_header.jsp" %>

<h5 class="mb-3">公告管理</h5>

<%-- 发布公告 --%>
<div class="card mb-3">
    <div class="card-header bg-white fw-bold">发布新公告</div>
    <div class="card-body">
        <form action="${ctx}/admin/notice/add" method="post">
            <div class="mb-2">
                <input type="text" name="title" class="form-control" required placeholder="公告标题" maxlength="100">
            </div>
            <div class="mb-2">
                <textarea name="content" class="form-control" rows="3" placeholder="公告内容（支持换行）"></textarea>
            </div>
            <button class="btn btn-primary">发布公告</button>
        </form>
    </div>
</div>

<%-- 公告列表（行内编辑） --%>
<div class="card">
    <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
            <thead style="background:#f7f9fd;">
            <tr>
                <th style="width:60px;">ID</th>
                <th>公告标题 / 内容</th>
                <th style="width:150px;">发布时间</th>
                <th style="width:100px;">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${notices}" var="n">
                <tr>
                    <td>${n.id}</td>
                    <td>
                        <form action="${ctx}/admin/notice/update" method="post">
                            <input type="hidden" name="id" value="${n.id}">
                            <input type="text" name="title" value="${n.title}" class="form-control form-control-sm mb-1" required>
                            <textarea name="content" class="form-control form-control-sm" rows="2">${n.content}</textarea>
                            <button class="btn btn-sm btn-outline-primary mt-1">保存修改</button>
                        </form>
                    </td>
                    <td class="small text-muted">${n.timeText}</td>
                    <td>
                        <a href="${ctx}/admin/notice/delete?id=${n.id}" class="btn btn-sm btn-outline-danger"
                           onclick="return confirm('确定删除公告「${n.title}」吗？')">删除</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty notices}">
                <tr><td colspan="4" class="text-center text-muted py-4">还没有公告，请先发布</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="_footer.jsp" %>
