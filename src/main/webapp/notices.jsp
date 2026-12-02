<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 公告列表页：对游客开放 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="平台公告"/>
<%@ include file="common/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header">&#x1F4E2; 平台公告</div>
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${empty notices}">
                        <div class="empty-state"><span class="ico">&#x1F4ED;</span>暂无公告</div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${notices}" var="n">
                            <div class="p-3 border-bottom">
                                <div class="d-flex justify-content-between align-items-center gap-2">
                                    <span class="fw-bold" style="font-size:15px;">${n.title}</span>
                                    <span class="text-muted" style="font-size:12px;">${n.timeText}</span>
                                </div>
                                <div class="small text-muted mt-2 msg-box" style="font-size:13px;line-height:1.8;">${n.content}</div>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<%@ include file="common/footer.jsp" %>
