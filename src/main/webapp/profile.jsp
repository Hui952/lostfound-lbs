<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 个人中心：资料修改（昵称/头像/电话）+ 我的发布 / 我的收藏 / 我的留言
     数据由 /user/profile 加载后转发到本页 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="个人中心"/>
<%@ include file="common/header.jsp" %>

<div class="row g-3">
    <%-- 左侧：个人资料 --%>
    <div class="col-lg-3">
        <div class="card mb-3">
            <div class="card-body text-center py-4">
                <c:choose>
                    <c:when test="${empty sessionScope.loginUser.avatar}">
                        <span class="avatar-circle d-inline-flex" style="width:84px;height:84px;font-size:34px;">
                            ${fn:substring(sessionScope.loginUser.nickname,0,1)}
                        </span>
                    </c:when>
                    <c:otherwise>
                        <img src="${ctx}${sessionScope.loginUser.avatar}" class="rounded-circle"
                             style="width:84px;height:84px;object-fit:cover;" alt="头像">
                    </c:otherwise>
                </c:choose>
                <h6 class="mt-3 mb-0" style="font-weight:650;">${sessionScope.loginUser.nickname}</h6>
                <div class="text-muted small">@${sessionScope.loginUser.username}</div>
                <c:if test="${not empty sessionScope.loginUser.phone}">
                    <div class="text-muted small mt-1">&#x1F4DE; ${sessionScope.loginUser.phone}</div>
                </c:if>
                <div class="text-muted small">注册于 ${sessionScope.loginUser.timeText}</div>
                <button class="btn btn-outline-primary btn-sm mt-3" data-bs-toggle="modal" data-bs-target="#editProfileModal">
                    &#x270F; 修改资料 / 头像
                </button>
            </div>
        </div>
        <div class="card">
            <div class="card-body small text-muted lh-lg">
                · 发布的信息可在「我的发布」中管理；<br>
                · 收藏的信息会出现在「我的收藏」；<br>
                · 昵称和头像会展示在你发布的信息中。
            </div>
        </div>
    </div>

    <%-- 右侧：我的发布 / 收藏 / 留言 --%>
    <div class="col-lg-9">
        <c:if test="${not empty param.msg}">
            <div class="alert alert-info">${param.msg}</div>
        </c:if>

        <ul class="nav nav-pills gap-1 mb-3">
            <li class="nav-item">
                <a class="nav-link ${tab == 'posts' ? 'active' : ''}" href="${ctx}/user/profile?tab=posts">我的发布</a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${tab == 'favorites' ? 'active' : ''}" href="${ctx}/user/profile?tab=favorites">我的收藏</a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${tab == 'comments' ? 'active' : ''}" href="${ctx}/user/profile?tab=comments">我的留言</a>
            </li>
        </ul>

        <%-- ===== 我的发布 ===== --%>
        <c:if test="${tab == 'posts'}">
            <c:choose>
                <c:when test="${empty myPosts.list}">
                    <div class="card"><div class="card-body empty-state py-4"><span class="ico">&#x1F4C4;</span>还没有发布任何信息
                        <div class="mt-2"><a href="${ctx}/post/publish" class="btn btn-primary btn-sm">去发布</a></div>
                    </div></div>
                </c:when>
                <c:otherwise>
                    <div class="card">
                        <div class="card-body p-0">
                            <table class="table table-hover align-middle mb-0">
                                <thead style="background:#f7f9fd;">
                                <tr><th class="ps-3">标题</th><th>类型</th><th>状态</th><th>发布时间</th><th class="text-end pe-3" style="width:140px;">操作</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${myPosts.list}" var="p">
                                    <tr>
                                        <td class="ps-3"><a href="${ctx}/post/detail?id=${p.id}" class="text-decoration-none text-dark">${p.title}</a></td>
                                        <td><span class="pill ${p.type == 1 ? 'pill-type-found' : 'pill-type-lost'}">${p.typeText}</span></td>
                                        <td><span class="pill ${p.status == 1 ? 'pill-status-1' : (p.status == 2 ? 'pill-status-2' : 'pill-status-0')}">${p.statusText}</span></td>
                                        <td class="small text-muted">${p.timeText}</td>
                                        <td class="text-end pe-3">
                                            <a href="${ctx}/post/detail?id=${p.id}" class="btn btn-sm btn-outline-primary">查看</a>
                                            <a href="${ctx}/post/delete?id=${p.id}" class="btn btn-sm btn-outline-danger"
                                               onclick="return confirm('确定删除这条信息吗？')">删除</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                    <jsp:include page="/common/pagination.jsp">
                        <jsp:param name="url" value="${ctx}/user/profile"/>
                        <jsp:param name="tab" value="posts"/>
                    </jsp:include>
                </c:otherwise>
            </c:choose>
        </c:if>

        <%-- ===== 我的收藏 ===== --%>
        <c:if test="${tab == 'favorites'}">
            <c:choose>
                <c:when test="${empty myFavorites.list}">
                    <div class="card"><div class="card-body empty-state py-4"><span class="ico">&#x2B50;</span>还没有收藏任何信息</div></div>
                </c:when>
                <c:otherwise>
                    <div class="card">
                        <div class="card-body p-0">
                            <table class="table table-hover align-middle mb-0">
                                <thead style="background:#f7f9fd;">
                                <tr><th class="ps-3">帖子标题</th><th>类型</th><th>状态</th><th>收藏时间</th><th class="text-end pe-3" style="width:90px;">操作</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${myFavorites.list}" var="f">
                                    <tr>
                                        <td class="ps-3"><a href="${ctx}/post/detail?id=${f.postId}" class="text-decoration-none text-dark">${f.postTitle}</a></td>
                                        <td><span class="pill ${f.postType == 1 ? 'pill-type-found' : 'pill-type-lost'}">${f.postType == 1 ? '招领' : '寻物'}</span></td>
                                        <td><span class="pill ${f.postStatus == 2 ? 'pill-status-2' : 'pill-status-1'}">${f.postStatus == 1 ? '待认领' : (f.postStatus == 2 ? '已归还' : '未知')}</span></td>
                                        <td class="small text-muted">${f.timeText}</td>
                                        <td class="text-end pe-3"><a href="${ctx}/post/detail?id=${f.postId}" class="btn btn-sm btn-outline-primary">查看</a></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                    <jsp:include page="/common/pagination.jsp">
                        <jsp:param name="url" value="${ctx}/user/profile"/>
                        <jsp:param name="tab" value="favorites"/>
                    </jsp:include>
                </c:otherwise>
            </c:choose>
        </c:if>

        <%-- ===== 我的留言 ===== --%>
        <c:if test="${tab == 'comments'}">
            <c:choose>
                <c:when test="${empty myComments.list}">
                    <div class="card"><div class="card-body empty-state py-4"><span class="ico">&#x1F4AC;</span>还没有发表过留言</div></div>
                </c:when>
                <c:otherwise>
                    <div class="card">
                        <div class="card-body p-0">
                            <table class="table table-hover align-middle mb-0">
                                <thead style="background:#f7f9fd;">
                                <tr><th class="ps-3">留言内容</th><th>所在帖子</th><th>时间</th><th class="text-end pe-3" style="width:90px;">操作</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${myComments.list}" var="cm">
                                    <tr>
                                        <td class="ps-3 small">${cm.content}</td>
                                        <td><a href="${ctx}/post/detail?id=${cm.postId}#comments" class="text-decoration-none">查看帖子</a></td>
                                        <td class="small text-muted">${cm.timeText}</td>
                                        <td class="text-end pe-3"><a href="${ctx}/post/detail?id=${cm.postId}#comments" class="btn btn-sm btn-outline-primary">查看</a></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                    <jsp:include page="/common/pagination.jsp">
                        <jsp:param name="url" value="${ctx}/user/profile"/>
                        <jsp:param name="tab" value="comments"/>
                    </jsp:include>
                </c:otherwise>
            </c:choose>
        </c:if>
    </div>
</div>

<%-- ===== 修改资料弹窗 ===== --%>
<div class="modal fade" id="editProfileModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${ctx}/user/updateProfile" method="post" enctype="multipart/form-data">
                <div class="modal-header">
                    <h5 class="modal-title">修改资料</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label">昵称</label>
                        <input type="text" name="nickname" class="form-control" value="${sessionScope.loginUser.nickname}" required maxlength="20">
                    </div>
                    <div class="mb-3">
                        <label class="form-label">头像</label>
                        <input type="file" name="avatar" class="form-control" accept="image/*">
                        <div class="form-text">支持 jpg / png / gif / webp，不超过 10MB；不选择则保持原头像</div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">联系电话</label>
                        <input type="text" name="phone" class="form-control" value="${sessionScope.loginUser.phone}">
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-light border" data-bs-dismiss="modal">取消</button>
                    <button type="submit" class="btn btn-primary">保存</button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="common/footer.jsp" %>
