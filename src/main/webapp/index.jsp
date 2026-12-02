<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 信息大厅：失物/招领信息列表
     支持：LBS距离就近排序、关键词搜索、按寻物/招领筛选、按分类筛选、按时间排序、分页 --%>
<%-- 直接访问本页（如根路径欢迎页）时无列表数据，自动跳转到信息大厅 Servlet 加载数据 --%>
<% if (request.getAttribute("postList") == null) {
    response.sendRedirect(request.getContextPath() + "/post/list");
    return;
} %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="信息大厅"/>
<%@ include file="common/header.jsp" %>

<div class="row g-3">
    <%-- 左侧/上方：搜索 + 筛选 --%>
    <div class="col-12">
        <div class="card">
            <div class="card-body pb-2">
                <form action="${ctx}/post/list" method="get" id="filterForm">
                    <%-- 筛选状态保存在隐藏字段里，点击标签直接提交 --%>
                    <input type="hidden" name="type" id="fType" value="${curType}">
                    <input type="hidden" name="categoryId" id="fCat" value="${empty curCategory ? 0 : curCategory}">
                    <input type="hidden" name="userLat" id="userLat" value="${curLat}">
                    <input type="hidden" name="userLng" id="userLng" value="${curLng}">

                    <%-- 搜索行 --%>
                    <div class="d-flex flex-wrap gap-2 align-items-center">
                        <div class="input-group" style="max-width:560px;flex:1 1 300px">
                            <input type="text" name="keyword" value="${curKeyword}" class="form-control"
                                   placeholder="搜索物品名称或描述，如：手机 / 校园卡 / 钥匙">
                            <button class="btn btn-primary px-4" type="submit">搜索</button>
                        </div>
                        <a href="${ctx}/post/publish" class="btn btn-outline-primary ms-auto">
                            <span class="me-1">+</span>发布信息
                        </a>
                    </div>

                    <%-- 类型切换 + 排序 --%>
                    <div class="d-flex flex-wrap justify-content-between align-items-center mt-3 gap-2">
                        <div class="seg" role="group" aria-label="信息类型">
                            <button type="button" class="seg-item ${empty curType ? 'active' : ''}" data-type="">全部</button>
                            <button type="button" class="seg-item ${curType == '0' ? 'active' : ''}" data-type="0">寻物</button>
                            <button type="button" class="seg-item ${curType == '1' ? 'active' : ''}" data-type="1">招领</button>
                        </div>
                        <div class="d-flex align-items-center gap-2">
                            <span class="small text-muted">排序</span>
                            <select name="sort" class="form-select form-select-sm" style="width:auto" onchange="this.form.submit()">
                                <option value="distance" ${curSort == 'distance' ? 'selected' : ''}>距离最近</option>
                                <option value="time_desc" ${curSort == 'time_desc' ? 'selected' : ''}>最新发布</option>
                                <option value="time_asc" ${curSort == 'time_asc' ? 'selected' : ''}>最早发布</option>
                            </select>
                        </div>
                    </div>

                    <%-- 分类标签：一键筛选 --%>
                    <div class="mt-3 mb-1">
                        <button type="button" class="cat-chip ${empty curCategory or curCategory == '0' ? 'active' : ''}" data-cat="0">
                            <span>&#x1F4CB;</span>全部分类
                        </button>
                        <c:forEach items="${categories}" var="cat">
                            <c:choose>
                                <c:when test="${cat.name == '电子数码'}"><c:set var="icon" value="&#x1F4F1;"/></c:when>
                                <c:when test="${cat.name == '证件卡片'}"><c:set var="icon" value="&#x1F194;"/></c:when>
                                <c:when test="${cat.name == '书本资料'}"><c:set var="icon" value="&#x1F4DA;"/></c:when>
                                <c:when test="${cat.name == '随身物品'}"><c:set var="icon" value="&#x1F392;"/></c:when>
                                <c:when test="${cat.name == '衣物鞋帽'}"><c:set var="icon" value="&#x1F455;"/></c:when>
                                <c:when test="${cat.name == '水杯雨伞'}"><c:set var="icon" value="&#x2602;&#xFE0F;"/></c:when>
                                <c:otherwise><c:set var="icon" value="&#x1F4E6;"/></c:otherwise>
                            </c:choose>
                            <button type="button" class="cat-chip ${curCategory == cat.id ? 'active' : ''}" data-cat="${cat.id}">
                                <span>${icon}</span>${cat.name}
                            </button>
                        </c:forEach>
                    </div>
                    <div class="small text-muted" id="locTip" style="font-size:12px">正在获取你的位置用于距离排序…</div>
                </form>
            </div>
        </div>
    </div>

    <%-- 信息列表 --%>
    <div class="col-lg-9">
        <c:if test="${not empty param.msg}">
            <div class="alert alert-info">${param.msg}</div>
        </c:if>

        <div class="d-flex justify-content-between align-items-center mb-2 px-1">
            <span class="small text-muted">共 <b class="text-dark">${pageBean.totalCount}</b> 条信息</span>
            <c:if test="${not empty curKeyword}">
                <span class="small text-muted">关键词：<b class="text-dark">${curKeyword}</b></span>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${empty postList}">
                <div class="card">
                    <div class="card-body empty-state">
                        <span class="ico">&#x1F50D;</span>
                        没有找到相关信息，换个关键词或分类试试<br>
                        <a href="${ctx}/post/publish" class="btn btn-primary btn-sm mt-3">发布一条信息</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${postList}" var="p">
                    <div class="card post-card mb-2">
                        <div class="card-body py-3">
                            <div class="d-flex gap-3" style="min-width:0">
                                <%-- 首图 / 占位 --%>
                                <a href="${ctx}/post/detail?id=${p.id}" class="post-thumb text-decoration-none">
                                    <c:choose>
                                        <c:when test="${not empty p.image1}">
                                            <img src="${ctx}${p.image1}" alt="物品图片">
                                        </c:when>
                                        <c:otherwise>&#x1F4E6;</c:otherwise>
                                    </c:choose>
                                </a>
                                <div class="flex-grow-1" style="min-width:0">
                                    <div class="d-flex align-items-center flex-wrap gap-2 mb-1">
                                        <span class="pill ${p.type == 1 ? 'pill-type-found' : 'pill-type-lost'}">${p.typeText}</span>
                                        <c:if test="${not empty p.categoryName}">
                                            <span class="pill pill-cat">${p.categoryName}</span>
                                        </c:if>
                                        <c:if test="${p.anonymous == 1}">
                                            <span class="pill pill-status-0">匿名</span>
                                        </c:if>
                                        <c:if test="${p.status == 2}">
                                            <span class="pill pill-status-2">已归还</span>
                                        </c:if>
                                        <span class="ms-auto post-meta">${p.distanceText}</span>
                                    </div>
                                    <a href="${ctx}/post/detail?id=${p.id}" class="post-title d-block text-decoration-none">${p.title}</a>
                                    <div class="post-desc">${fn:substring(p.description, 0, 80)}</div>
                                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 post-meta">
                                        <span class="d-flex align-items-center gap-1">
                                            <c:choose>
                                                <c:when test="${empty p.avatar}">
                                                    <span class="avatar-circle" style="width:20px;height:20px;font-size:11px;">${fn:substring(p.displayNickname,0,1)}</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <img src="${ctx}${p.avatar}" class="avatar-img" style="width:20px;height:20px;" alt="">
                                                </c:otherwise>
                                            </c:choose>
                                            ${p.displayNickname}
                                            <span class="mx-1">·</span>${p.locationName}
                                            <span class="mx-1">·</span>${p.timeText}
                                        </span>
                                        <span class="d-flex gap-3">
                                            <span>&#x2B50; ${p.favoriteCount}</span>
                                            <span>&#x1F4AC; ${p.commentCount}</span>
                                            <span>&#x1F91D; ${p.claimCount}</span>
                                        </span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>

                <%-- 分页 --%>
                <c:if test="${pageBean.totalPage > 1}">
                    <nav class="mt-3">
                        <ul class="pagination justify-content-center">
                            <c:set var="baseParams"
                                   value="type=${curType}&categoryId=${curCategory}&keyword=${curKeyword}&sort=${curSort}&userLat=${curLat}&userLng=${curLng}"/>
                            <li class="page-item ${pageBean.currentPage == 1 ? 'disabled' : ''}">
                                <a class="page-link" href="${ctx}/post/list?page=${pageBean.currentPage - 1}&${baseParams}">上一页</a>
                            </li>
                            <c:forEach begin="1" end="${pageBean.totalPage}" var="i">
                                <li class="page-item ${i == pageBean.currentPage ? 'active' : ''}">
                                    <a class="page-link" href="${ctx}/post/list?page=${i}&${baseParams}">${i}</a>
                                </li>
                            </c:forEach>
                            <li class="page-item ${pageBean.currentPage == pageBean.totalPage ? 'disabled' : ''}">
                                <a class="page-link" href="${ctx}/post/list?page=${pageBean.currentPage + 1}&${baseParams}">下一页</a>
                            </li>
                        </ul>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>

    <%-- 右侧：公告 + 使用提示 --%>
    <div class="col-lg-3">
        <div class="card mb-3">
            <div class="card-header">&#x1F4E2; 平台公告</div>
            <div class="card-body py-2">
                <c:forEach items="${notices}" var="n" varStatus="st">
                    <c:if test="${st.index < 3}">
                        <div class="small mb-2 border-bottom pb-2">
                            <a href="${ctx}/notice/list" class="text-decoration-none text-dark">${n.title}</a>
                            <div class="text-muted" style="font-size:12px;">${n.timeText}</div>
                        </div>
                    </c:if>
                </c:forEach>
                <c:if test="${empty notices}">
                    <div class="small text-muted py-2">暂无公告</div>
                </c:if>
                <a href="${ctx}/notice/list" class="small text-decoration-none">查看全部公告 &raquo;</a>
            </div>
        </div>

        <div class="card">
            <div class="card-header">&#x1F4A1; 使用小贴士</div>
            <div class="card-body small text-muted lh-lg">
                1. 发布时可上传最多 3 张照片，大图会自动压缩。<br>
                2. 打开定位后，信息按距离由近到远排列。<br>
                3. 捡到物品请发布「招领」，失主提交认领申请后由你确认归还。
            </div>
        </div>
    </div>
</div>

<script>
    // ============ 类型 / 分类标签：点击即筛选 ============
    document.querySelectorAll('.seg-item').forEach(function (btn) {
        btn.addEventListener('click', function () {
            document.getElementById('fType').value = this.dataset.type;
            document.getElementById('filterForm').submit();
        });
    });
    document.querySelectorAll('.cat-chip').forEach(function (chip) {
        chip.addEventListener('click', function () {
            document.getElementById('fCat').value = this.dataset.cat;
            document.getElementById('filterForm').submit();
        });
    });

    // ============ LBS：浏览器 Geolocation 获取当前位置 ============
    // 若 URL 中没有定位参数，则尝试获取经纬度并刷新页面（携带定位参数）
    var params = new URLSearchParams(window.location.search);
    var locTip = document.getElementById('locTip');
    if (!params.get("userLat") || !params.get("userLng")) {
        if (navigator.geolocation) {
            navigator.geolocation.getCurrentPosition(
                function (pos) {
                    var lat = pos.coords.latitude.toFixed(6);
                    var lng = pos.coords.longitude.toFixed(6);
                    params.set("userLat", lat);
                    params.set("userLng", lng);
                    window.location.replace(window.location.pathname + "?" + params.toString());
                },
                function (err) {
                    if (locTip) locTip.textContent = "未能获取位置，已按时间排序（可在发布时手动填写地点）。";
                },
                { timeout: 5000 }
            );
        } else {
            if (locTip) locTip.textContent = "浏览器不支持定位，已按时间排序。";
        }
    } else {
        if (locTip) locTip.textContent = "已定位到你的当前位置，信息按距离就近排序。";
    }
</script>

<%@ include file="common/footer.jsp" %>
