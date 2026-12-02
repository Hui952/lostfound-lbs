<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 修改密码页 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="修改密码"/>
<%@ include file="common/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-5">
        <div class="card">
            <div class="card-header">&#x1F512; 修改密码</div>
            <div class="card-body p-4">
                <div class="small text-muted mb-3">为了账号安全，建议定期更换密码。</div>
                <c:if test="${not empty param.msg}">
                    <div class="alert alert-warning py-2">${param.msg}</div>
                </c:if>
                <form action="${ctx}/user/updatePassword" method="post" onsubmit="return checkForm()">
                    <div class="mb-3">
                        <label class="form-label">旧密码</label>
                        <input type="password" name="oldPassword" class="form-control" required placeholder="请输入当前密码">
                    </div>
                    <div class="mb-3">
                        <label class="form-label">新密码</label>
                        <input type="password" name="newPassword" id="newPassword" class="form-control" required minlength="6"
                               placeholder="至少 6 位">
                    </div>
                    <div class="mb-3">
                        <label class="form-label">确认新密码</label>
                        <input type="password" name="confirmPassword" id="confirmPassword" class="form-control" required
                               placeholder="再次输入新密码">
                    </div>
                    <button type="submit" class="btn btn-primary w-100">确认修改</button>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    function checkForm() {
        var p1 = document.getElementById("newPassword").value;
        var p2 = document.getElementById("confirmPassword").value;
        if (p1 !== p2) {
            alert("两次输入的新密码不一致");
            return false;
        }
        return true;
    }
</script>

<%@ include file="common/footer.jsp" %>
