<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- 私信对话页：数据由 ChatServlet(/chat/view) 加载 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="私信对话"/>
<%@ include file="common/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card">
            <%-- 顶部：对方信息 + 返回 --%>
            <div class="card-header d-flex justify-content-between align-items-center">
                <div class="d-flex align-items-center gap-2">
                    <c:choose>
                        <c:when test="${empty other.avatar}">
                            <span class="avatar-circle">${fn:substring(other.nickname,0,1)}</span>
                        </c:when>
                        <c:otherwise>
                            <img src="${ctx}${other.avatar}" class="avatar-img" alt="头像">
                        </c:otherwise>
                    </c:choose>
                    <div>
                        <div class="fw-bold" style="font-size:15px;">${other.nickname}</div>
                        <div class="text-muted" style="font-size:12px;">与 TA 的私信记录</div>
                    </div>
                </div>
                <a class="btn btn-sm btn-outline-secondary" href="${ctx}/chat/list">返回私信列表</a>
            </div>

            <%-- 来源帖子（从帖子详情点“私信 TA”进来时显示） --%>
            <c:if test="${not empty sourcePost}">
                <div class="px-3 py-2 border-bottom" style="background:#f5f9ff;font-size:13px;">
                    &#x1F4CE; 关于帖子：
                    <a href="${ctx}/post/detail?id=${sourcePost.id}" class="fw-bold" style="color:#2563eb;">《${sourcePost.title}》</a>
                </div>
            </c:if>

            <%-- 消息气泡区 --%>
            <div class="card-body chat-body" id="chatBody">
                <c:choose>
                    <c:when test="${empty chatMessages}">
                        <div class="empty-state" style="padding:36px 0;">
                            <span class="ico">&#x1F44B;</span>还没有聊天记录，发送第一条私信吧
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${chatMessages}" var="m">
                            <c:choose>
                                <%-- 自己发送：右侧蓝色气泡 --%>
                                <c:when test="${m.fromId == sessionScope.loginUser.id}">
                                    <div class="d-flex justify-content-end mb-3">
                                        <div style="max-width:76%;text-align:right;">
                                            <div class="bubble bubble-me">${fn:escapeXml(m.content)}</div>
                                            <div class="text-muted mt-1" style="font-size:11px;">
                                                ${m.timeText}
                                            </div>
                                        </div>
                                    </div>
                                </c:when>
                                <%-- 对方发送：左侧白色气泡 + 头像 --%>
                                <c:otherwise>
                                    <div class="d-flex align-items-start gap-2 mb-3">
                                        <c:choose>
                                            <c:when test="${empty m.fromAvatar}">
                                                <span class="avatar-circle" style="flex:none;">${fn:substring(m.fromNickname,0,1)}</span>
                                            </c:when>
                                            <c:otherwise>
                                                <img src="${ctx}${m.fromAvatar}" class="avatar-img" style="flex:none;" alt="头像">
                                            </c:otherwise>
                                        </c:choose>
                                        <div style="max-width:76%;">
                                            <div class="bubble bubble-other">${fn:escapeXml(m.content)}</div>
                                            <div class="text-muted mt-1" style="font-size:11px;">
                                                ${m.timeText}
                                            </div>
                                        </div>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

            <%-- 发送框 --%>
            <div class="card-footer bg-white">
                <form method="post" action="${ctx}/chat/send" class="d-flex gap-2 align-items-center">
                    <input type="hidden" name="with" value="${other.id}">
                    <c:if test="${not empty sourcePost}">
                        <input type="hidden" name="postId" value="${sourcePost.id}">
                    </c:if>
                    <input type="text" class="form-control" name="content" maxlength="500"
                           placeholder="输入私信内容，最多 500 字…" autocomplete="off" required>
                    <button type="submit" class="btn btn-primary px-4" style="white-space:nowrap;min-width:66px;">发送</button>
                </form>
            </div>
        </div>
    </div>
</div>

<style>
    .chat-body { background: #f6f8fb; max-height: 540px; overflow-y: auto; }
    .bubble {
        display: inline-block; padding: 9px 13px; border-radius: 14px;
        font-size: 14px; line-height: 1.6; text-align: left;
        word-break: break-word; white-space: pre-wrap;
    }
    .bubble-me { background: #2563eb; color: #fff; border-bottom-right-radius: 4px; }
    .bubble-other { background: #fff; color: #0f172a; border: 1px solid #e6ebf5; border-bottom-left-radius: 4px; }
</style>

<script>
    // 打开对话自动滚到最新一条
    (function () {
        var box = document.getElementById('chatBody');
        if (box) { box.scrollTop = box.scrollHeight; }
    })();
</script>

<%@ include file="common/footer.jsp" %>
