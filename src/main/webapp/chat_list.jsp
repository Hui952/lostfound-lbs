<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- 我的私信：会话列表，数据由 ChatServlet(/chat/list) 加载 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="我的私信"/>
<%@ include file="common/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header">
                &#x1F4AC; 我的私信
                <span class="text-muted small fw-normal">共 ${fn:length(conversations)} 个联系人</span>
            </div>
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${empty conversations}">
                        <div class="empty-state">
                            <span class="ico">&#x1F4ED;</span>暂无私信
                            <div class="small text-muted mt-2">在帖子详情页点击「私信 TA」即可联系发布人</div>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${conversations}" var="cv">
                            <a class="chat-row d-flex gap-3 p-3 border-bottom text-decoration-none" href="${ctx}/chat/view?with=${cv.otherId}">
                                <c:choose>
                                    <c:when test="${empty cv.otherAvatar}">
                                        <span class="avatar-circle">${fn:substring(cv.otherName,0,1)}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <img src="${ctx}${cv.otherAvatar}" class="avatar-img" alt="头像">
                                    </c:otherwise>
                                </c:choose>
                                <div class="flex-grow-1" style="min-width:0;">
                                    <div class="d-flex justify-content-between align-items-center gap-2">
                                        <span class="fw-bold" style="font-size:15px;color:#0f172a;">${fn:escapeXml(cv.otherName)}</span>
                                        <span class="text-muted" style="font-size:12px;flex:none;">
                                            ${cv.timeText}
                                        </span>
                                    </div>
                                    <div class="small text-muted mt-1 text-truncate">${fn:escapeXml(cv.content)}</div>
                                </div>
                                <c:if test="${cv.unread > 0}">
                                    <span class="nav-dot" style="align-self:center;">${cv.unread > 99 ? '99+' : cv.unread}</span>
                                </c:if>
                            </a>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<style>
    .chat-row:hover { background: #f6f9ff; }
</style>

<%@ include file="common/footer.jsp" %>
