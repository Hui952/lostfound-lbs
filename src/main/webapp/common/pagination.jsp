<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 通用分页组件
     用法：
     <jsp:include page="/common/pagination.jsp">
         <jsp:param name="url" value="${ctx}/user/profile"/>   <!-- 分页基础地址 -->
         <jsp:param name="tab" value="posts"/>                 <!-- 附带参数（可省略） -->
         <jsp:param name="pageBeanName" value="myPosts"/>      <!-- request 中 PageBean 的属性名 -->
     </jsp:include> --%>
<%-- 未显式指定 pageBeanName 时，按 tab 推断对应的 PageBean --%>
<c:set var="pbName" value="${empty param.pageBeanName
        ? (param.tab == 'posts' ? 'myPosts' : (param.tab == 'favorites' ? 'myFavorites' : 'myComments'))
        : param.pageBeanName}"/>
<c:set var="pb" value="${requestScope[pbName]}"/>
<c:if test="${pb.totalPage > 1}">
    <nav class="mt-3">
        <ul class="pagination justify-content-center">
            <li class="page-item ${pb.currentPage == 1 ? 'disabled' : ''}">
                <a class="page-link" href="${param.url}?page=${pb.currentPage - 1}&tab=${param.tab}">上一页</a>
            </li>
            <c:forEach begin="1" end="${pb.totalPage}" var="i">
                <li class="page-item ${i == pb.currentPage ? 'active' : ''}">
                    <a class="page-link" href="${param.url}?page=${i}&tab=${param.tab}">${i}</a>
                </li>
            </c:forEach>
            <li class="page-item ${pb.currentPage == pb.totalPage ? 'disabled' : ''}">
                <a class="page-link" href="${param.url}?page=${pb.currentPage + 1}&tab=${param.tab}">下一页</a>
            </li>
        </ul>
    </nav>
</c:if>
