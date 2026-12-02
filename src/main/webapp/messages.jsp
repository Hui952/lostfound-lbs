<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 消息通知页：数据由 /user/messages 加载后转发到本页，进入页面自动标记已读 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="消息通知"/>
<%@ include file="common/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header">
                &#x1F514; 消息通知
                <span class="text-muted small fw-normal">共 ${fn:length(messages)} 条</span>
            </div>
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${empty messages}">
                        <div class="empty-state"><span class="ico">&#x1F515;</span>暂无消息</div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${messages}" var="m">
                            <%-- 带帖子ID的消息整行可点击，跳转到对应帖子详情 --%>
                            <c:choose>
                                <c:when test="${not empty m.postId}">
                                    <a class="msg-row d-flex gap-3 p-3 border-bottom text-decoration-none"
                                       href="${ctx}/post/detail?id=${m.postId}"
                                       style="${m.unread ? 'background:#f7faff;' : ''}">
                                        <span style="width:8px;height:8px;border-radius:50%;margin-top:8px;flex:none;background:${m.unread ? '#2563eb' : '#e2e8f0'};"></span>
                                        <div class="flex-grow-1">
                                            <div class="d-flex justify-content-between align-items-center gap-2">
                                                <span class="fw-bold" style="font-size:14px;color:#0f172a;">${m.title}</span>
                                                <span class="text-muted" style="font-size:12px;flex:none;">${m.timeText}</span>
                                            </div>
                                            <div class="small text-muted mt-1 msg-box">${m.content}</div>
                                            <div class="mt-2" style="font-size:12px;color:#2563eb;">查看相关帖子 &rsaquo;</div>
                                        </div>
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <div class="d-flex gap-3 p-3 border-bottom" style="${m.unread ? 'background:#f7faff;' : ''}">
                                        <span style="width:8px;height:8px;border-radius:50%;margin-top:8px;flex:none;background:${m.unread ? '#2563eb' : '#e2e8f0'};"></span>
                                        <div class="flex-grow-1">
                                            <div class="d-flex justify-content-between align-items-center gap-2">
                                                <span class="fw-bold" style="font-size:14px;">${m.title}</span>
                                                <span class="text-muted" style="font-size:12px;flex:none;">${m.timeText}</span>
                                            </div>
                                            <div class="small text-muted mt-1 msg-box">${m.content}</div>
                                        </div>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<%@ include file="common/footer.jsp" %>
