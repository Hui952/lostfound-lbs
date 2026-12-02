<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 分类管理页：新增、修改、删除物品分类
     数据由 /admin/category/list（AdminCategoryServlet）转发 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:if test="${categories == null}">
    <c:redirect url="${ctx}/admin/category/list"/>
</c:if>
<c:set var="pageTitle" value="分类管理"/>
<%@ include file="_header.jsp" %>

<h5 class="mb-3">物品分类管理</h5>

<%-- 新增分类 --%>
<div class="card mb-3">
    <div class="card-header bg-white fw-bold">新增分类</div>
    <div class="card-body">
        <form action="${ctx}/admin/category/add" method="post" class="row g-2 align-items-end">
            <div class="col-md-4">
                <label class="form-label small text-muted">分类名称</label>
                <input type="text" name="name" class="form-control" required placeholder="如：体育器材">
            </div>
            <div class="col-md-3">
                <label class="form-label small text-muted">排序（越小越靠前）</label>
                <input type="number" name="sort" class="form-control" value="0">
            </div>
            <div class="col-md-2">
                <button class="btn btn-primary">添加</button>
            </div>
        </form>
    </div>
</div>

<%-- 分类列表（行内编辑） --%>
<div class="card">
    <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
            <thead style="background:#f7f9fd;">
            <tr>
                <th style="width:60px;">ID</th>
                <th style="width:60px;">图标</th>
                <th>分类名称</th>
                <th style="width:120px;">排序</th>
                <th style="width:120px;">帖子数</th>
                <th style="width:200px;">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${categories}" var="cat">
                <tr>
                    <td>${cat.id}</td>
                    <td style="font-size:18px;">
                        <c:choose>
                            <c:when test="${cat.name == '电子数码'}">&#x1F4F1;</c:when>
                            <c:when test="${cat.name == '证件卡片'}">&#x1F194;</c:when>
                            <c:when test="${cat.name == '书本资料'}">&#x1F4DA;</c:when>
                            <c:when test="${cat.name == '随身物品'}">&#x1F392;</c:when>
                            <c:when test="${cat.name == '衣物鞋帽'}">&#x1F455;</c:when>
                            <c:when test="${cat.name == '水杯雨伞'}">&#x2602;&#xFE0F;</c:when>
                            <c:otherwise>&#x1F4E6;</c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <form action="${ctx}/admin/category/update" method="post" class="d-flex gap-2">
                            <input type="hidden" name="id" value="${cat.id}">
                            <input type="text" name="name" value="${cat.name}" class="form-control form-control-sm" required style="width:160px;">
                            <input type="number" name="sort" value="${cat.sort}" class="form-control form-control-sm" style="width:80px;">
                            <button class="btn btn-sm btn-outline-primary">保存</button>
                        </form>
                    </td>
                    <td class="text-muted small">${cat.sort}</td>
                    <td>
                        <c:set var="found" value="false"/>
                        <c:forEach items="${categoryStats}" var="row">
                            <c:if test="${row[0] == cat.name}">
                                <c:set var="found" value="true"/>
                                <span class="pill pill-cat">${row[1]}</span>
                            </c:if>
                        </c:forEach>
                        <c:if test="${!found}"><span class="pill pill-cat">0</span></c:if>
                    </td>
                    <td>
                        <a href="${ctx}/admin/category/delete?id=${cat.id}" class="btn btn-sm btn-outline-danger"
                           onclick="return confirm('确定删除分类「${cat.name}」吗？若该分类下有帖子则无法删除。')">删除</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty categories}">
                <tr><td colspan="6" class="text-center text-muted py-4">还没有分类，请先添加</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="_footer.jsp" %>
