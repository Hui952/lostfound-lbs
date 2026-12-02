<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 帖子详情页：查看内容、留言、收藏、认领申请（发布人审核） --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="${post.title}"/>
<%@ include file="common/header.jsp" %>

<style>
    .detail-img { display: inline-block; overflow: hidden; border-radius: 10px; }
    .detail-img img { width: 176px; height: 176px; object-fit: cover; display: block; transition: transform .2s; }
    .detail-img:hover img { transform: scale(1.04); }
    .info-row { display: flex; align-items: center; gap: 8px; padding: 7px 0; border-bottom: 1px dashed var(--line); font-size: 14px; }
    .info-row:last-child { border-bottom: 0; }
    .info-row .ico { width: 20px; text-align: center; }
    .info-row .k { color: var(--muted); width: 72px; flex: none; }
    .info-row .v { color: var(--ink); word-break: break-all; }
</style>

<div class="row g-3">
    <div class="col-lg-8">
        <%-- ===== 帖子主体 ===== --%>
        <div class="card mb-3">
            <div class="card-body p-4">
                <div class="d-flex align-items-center flex-wrap gap-2 mb-2">
                    <span class="pill ${post.type == 1 ? 'pill-type-found' : 'pill-type-lost'}">${post.typeText}</span>
                    <c:if test="${not empty post.categoryName}">
                        <span class="pill pill-cat">${post.categoryName}</span>
                    </c:if>
                    <span class="pill ${post.status == 1 ? 'pill-status-1' : (post.status == 2 ? 'pill-status-2' : 'pill-status-0')}">${post.statusText}</span>
                    <c:if test="${post.anonymous == 1}">
                        <span class="pill pill-status-0">匿名发布</span>
                    </c:if>
                    <span class="ms-auto small text-primary fw-bold">${post.distanceText}</span>
                </div>

                <h4 class="mb-3" style="font-weight:650;">${post.title}</h4>

                <div class="d-flex align-items-center gap-2 small text-muted mb-4">
                    <c:choose>
                        <c:when test="${empty post.avatar}">
                            <span class="avatar-circle">${fn:substring(post.displayNickname,0,1)}</span>
                        </c:when>
                        <c:otherwise>
                            <img src="${ctx}${post.avatar}" class="avatar-img" alt="头像">
                        </c:otherwise>
                    </c:choose>
                    <span>${post.displayNickname}</span>
                    <span>·</span>
                    <span>发布于 ${post.timeText}</span>
                </div>

                <%-- 图片（最多3张） --%>
                <c:if test="${not empty post.image1 || not empty post.image2 || not empty post.image3}">
                    <div class="d-flex gap-2 flex-wrap mb-4">
                        <c:if test="${not empty post.image1}">
                            <a href="${ctx}${post.image1}" target="_blank" class="detail-img">
                                <img src="${ctx}${post.image1}" alt="图片1">
                            </a>
                        </c:if>
                        <c:if test="${not empty post.image2}">
                            <a href="${ctx}${post.image2}" target="_blank" class="detail-img">
                                <img src="${ctx}${post.image2}" alt="图片2">
                            </a>
                        </c:if>
                        <c:if test="${not empty post.image3}">
                            <a href="${ctx}${post.image3}" target="_blank" class="detail-img">
                                <img src="${ctx}${post.image3}" alt="图片3">
                            </a>
                        </c:if>
                    </div>
                </c:if>

                <%-- 详细信息 --%>
                <div class="mb-3">
                    <div class="info-row">
                        <span class="ico">&#x1F4CD;</span><span class="k">物品位置</span><span class="v">${post.locationName}</span>
                    </div>
                    <c:if test="${post.lat != null && post.lng != null}">
                        <div class="info-row">
                            <span class="ico">&#x1F9ED;</span><span class="k">经纬度</span>
                            <span class="v">${post.lat}, ${post.lng}</span>
                        </div>
                    </c:if>
                    <c:if test="${post.mapped}">
                        <div class="info-row">
                            <span class="ico">&#x1F5FA;</span><span class="k">地图标记</span>
                            <span class="v">已在校园分布图上标记位置</span>
                        </div>
                    </c:if>
                    <div class="info-row">
                        <span class="ico">&#x1F4DE;</span><span class="k">联系方式</span><span class="v">${post.contact}</span>
                    </div>
                    <div class="info-row">
                        <span class="ico">&#x23F0;</span><span class="k">发布时间</span><span class="v">${post.timeText}</span>
                    </div>
                </div>

                <c:if test="${not empty post.description}">
                    <div class="msg-box p-3 rounded" style="background:#f7f9fd;font-size:14px;">${post.description}</div>
                </c:if>

                <%-- 校园地图位置：发布时在分布图上点的位置 --%>
                <c:if test="${post.mapped}">
                    <div class="mt-3">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <span class="fw-bold" style="font-size:14px;">&#x1F5FA; 物品位置示意</span>
                            <span class="text-muted" style="font-size:12px;">红点为发布时标记的位置</span>
                        </div>
                        <a href="${ctx}/static/img/campus-map.jpg" target="_blank"
                           style="display:block;position:relative;max-width:640px;border:1px solid var(--line);border-radius:12px;overflow:hidden;">
                            <img src="${ctx}/static/img/campus-map.jpg" alt="校园分布图位置"
                                 style="width:100%;display:block;">
                            <span style="position:absolute;left:${post.mapX}%;top:${post.mapY}%;width:20px;height:20px;border-radius:50%;background:#ef4444;border:3px solid #fff;box-shadow:0 1px 8px rgba(0,0,0,.4);transform:translate(-50%,-50%);"></span>
                        </a>
                    </div>
                </c:if>

                <%-- 操作按钮 --%>
                <div class="mt-4 pt-3 border-top d-flex flex-wrap gap-2 align-items-center">
                    <c:choose>
                        <c:when test="${empty sessionScope.loginUser}">
                            <a href="${ctx}/login.jsp" class="btn btn-primary btn-sm">登录后收藏 / 认领</a>
                        </c:when>
                        <c:otherwise>
                            <%-- 收藏 / 取消收藏 --%>
                            <a href="${ctx}/post/favorite?id=${post.id}"
                               class="btn btn-sm ${isFavorite ? 'btn-warning' : 'btn-outline-warning'}">
                                ${isFavorite ? '&#x2605; 已收藏' : '&#x2606; 收藏'}（${post.favoriteCount}）
                            </a>
                            <%-- 私信 TA：登录、非本人 --%>
                            <c:if test="${post.userId != sessionScope.loginUser.id}">
                                <a href="${ctx}/chat/view?with=${post.userId}&postId=${post.id}"
                                   class="btn btn-outline-primary btn-sm">&#x1F4AC; 私信 TA</a>
                            </c:if>
                            <%-- 认领申请：登录、非本人、帖子处于"待认领"状态 --%>
                            <c:if test="${post.status == 1 && post.userId != sessionScope.loginUser.id}">
                                <button type="button" class="btn btn-success btn-sm" data-bs-toggle="modal" data-bs-target="#claimModal">
                                    &#x1F91D; 我要认领
                                </button>
                            </c:if>
                            <%-- 删除：仅发布人本人 --%>
                            <c:if test="${post.userId == sessionScope.loginUser.id}">
                                <a href="${ctx}/post/delete?id=${post.id}" class="btn btn-outline-danger btn-sm"
                                   onclick="return confirm('确定删除这条信息吗？')">删除</a>
                            </c:if>
                            <c:if test="${post.status == 2}">
                                <span class="text-success small">&#x2705; 该物品已成功归还，感谢关注</span>
                            </c:if>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <%-- ===== 留言区 ===== --%>
        <div class="card mb-3" id="comments">
            <div class="card-header">&#x1F4AC; 留言（${post.commentCount}）</div>
            <div class="card-body">
                <c:if test="${not empty sessionScope.loginUser}">
                    <form action="${ctx}/comment/add" method="post" class="mb-4">
                        <input type="hidden" name="postId" value="${post.id}">
                        <div class="input-group">
                            <input type="text" name="content" class="form-control" maxlength="500"
                                   placeholder="留下你的线索或疑问…" required>
                            <button class="btn btn-primary" type="submit">发表</button>
                        </div>
                    </form>
                </c:if>
                <c:choose>
                    <c:when test="${empty comments}">
                        <div class="empty-state py-4"><span class="ico">&#x1F4AD;</span>还没有留言，快来抢沙发</div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${comments}" var="cm">
                            <div class="d-flex border-bottom py-3">
                                <c:choose>
                                    <c:when test="${empty cm.avatar}">
                                        <span class="avatar-circle me-2">${fn:substring(cm.nickname,0,1)}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <img src="${ctx}${cm.avatar}" class="avatar-img me-2" alt="">
                                    </c:otherwise>
                                </c:choose>
                                <div class="flex-grow-1">
                                    <div class="small">
                                        <span class="fw-bold">${cm.nickname}</span>
                                        <span class="text-muted ms-2" style="font-size:12px;">${cm.timeText}</span>
                                    </div>
                                    <div class="small mt-1" style="font-size:14px;">${cm.content}</div>
                                </div>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <%-- 右侧：认领申请管理（仅发布人可见） + 我的申请 --%>
    <div class="col-lg-4">
        <c:if test="${not empty claims}">
            <div class="card mb-3">
                <div class="card-header">&#x1F91D; 认领申请（${fn:length(claims)}）</div>
                <div class="card-body">
                    <c:forEach items="${claims}" var="cl">
                        <div class="border rounded p-2 mb-2 ${cl.status == 1 ? 'bg-success-subtle' : ''}" style="border-color:var(--line)!important;">
                            <div class="small fw-bold d-flex align-items-center gap-2">
                                ${cl.applicantNickname}
                                <span class="pill ${cl.status == 0 ? 'pill-status-0' : (cl.status == 1 ? 'pill-status-2' : 'pill-status-0')}">
                                    ${cl.statusText}
                                </span>
                            </div>
                            <div class="small text-muted" style="font-size:12px;">${cl.timeText}</div>
                            <c:if test="${not empty cl.message}">
                                <div class="small mt-1 msg-box">说明：${cl.message}</div>
                            </c:if>
                            <div class="small mt-1">联系方式：${cl.contact}</div>
                            <c:if test="${cl.status == 0}">
                                <div class="d-flex gap-2 mt-2">
                                    <form action="${ctx}/claim/audit" method="post">
                                        <input type="hidden" name="claimId" value="${cl.id}">
                                        <input type="hidden" name="pass" value="1">
                                        <button class="btn btn-success btn-sm" onclick="return confirm('确认该物品已归还给此人？')">确认归还</button>
                                    </form>
                                    <form action="${ctx}/claim/audit" method="post">
                                        <input type="hidden" name="claimId" value="${cl.id}">
                                        <input type="hidden" name="pass" value="0">
                                        <button class="btn btn-outline-secondary btn-sm">拒绝</button>
                                    </form>
                                </div>
                            </c:if>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </c:if>

        <%-- 我提交的认领申请记录 --%>
        <c:if test="${not empty myClaims}">
            <div class="card mb-3">
                <div class="card-header">我的认领申请</div>
                <div class="card-body py-2">
                    <c:forEach items="${myClaims}" var="mc">
                        <div class="small border-bottom py-2">
                            <span class="pill ${mc.status == 0 ? 'pill-status-0' : (mc.status == 1 ? 'pill-status-2' : 'pill-status-0')}">${mc.statusText}</span>
                            ${mc.postTitle}
                            <div class="text-muted" style="font-size:12px;">${mc.timeText}</div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </c:if>

        <div class="card">
            <div class="card-header">&#x1F512; 安全提示</div>
            <div class="card-body small text-muted lh-lg">
                认领时请核对物品特征，避免冒领；线下交接建议在校园公共区域进行。
            </div>
        </div>
    </div>
</div>

<%-- ===== 认领申请弹窗 ===== --%>
<div class="modal fade" id="claimModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${ctx}/claim/apply" method="post">
                <input type="hidden" name="postId" value="${post.id}">
                <div class="modal-header">
                    <h5 class="modal-title">提交认领申请</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label">认领说明（描述物品特征以证明是你的）</label>
                        <textarea name="message" class="form-control" rows="3" required maxlength="500"
                                  placeholder="例：黑色联想笔记本，外壳有贴纸，开机密码…"></textarea>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">你的联系方式</label>
                        <input type="text" name="contact" class="form-control" required placeholder="QQ / 微信 / 手机号">
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-light border" data-bs-dismiss="modal">取消</button>
                    <button type="submit" class="btn btn-success">提交申请</button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="common/footer.jsp" %>
