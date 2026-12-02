<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 发布信息页：寻物/招领
     LBS：浏览器 Geolocation 自动获取经纬度，也可手动填写地点
     图片：选图后在浏览器端自动压缩（>1.2MB），避免大图上传失败 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="pageTitle" value="发布信息"/>
<%@ include file="common/header.jsp" %>

<style>
    /* 分类图标选择卡片 */
    .cat-picker { display: grid; grid-template-columns: repeat(auto-fill, minmax(92px, 1fr)); gap: 8px; }
    .cat-option { position: relative; margin: 0; }
    .cat-option input { position: absolute; opacity: 0; pointer-events: none; }
    .cat-option-inner {
        display: flex; flex-direction: column; align-items: center; gap: 4px;
        padding: 10px 6px; border: 1px solid var(--line); border-radius: 10px;
        background: #fff; cursor: pointer; font-size: 13px; color: var(--ink-soft);
        transition: all .15s;
    }
    .cat-option-inner .ico { font-size: 20px; line-height: 1; }
    .cat-option:hover .cat-option-inner { border-color: #b9cdf7; }
    .cat-option input:checked + .cat-option-inner {
        border-color: var(--brand); background: var(--brand-soft);
        color: var(--brand-dark); font-weight: 600;
        box-shadow: 0 0 0 3px rgba(37, 99, 235, .10);
    }
    /* 图片上传框 */
    .upload-grid { display: flex; gap: 10px; flex-wrap: wrap; }
    .upload-box {
        position: relative; width: 108px; height: 108px; margin: 0;
        border: 1px dashed #cbd5e1; border-radius: 10px; background: #fafbfe;
        display: flex; align-items: center; justify-content: center;
        cursor: pointer; overflow: hidden; text-align: center;
    }
    .upload-box:hover { border-color: var(--brand); background: var(--brand-soft); }
    .upload-box img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; border-radius: 9px; }
    .upload-hint { font-size: 12px; color: var(--muted); line-height: 1.5; }
    .upload-hint .plus { font-size: 22px; display: block; line-height: 1; margin-bottom: 2px; }
    .upload-size {
        position: absolute; left: 0; right: 0; bottom: 0; font-size: 10px;
        background: rgba(15, 23, 42, .55); color: #fff; padding: 1px 4px; z-index: 2;
    }
    .form-section-title { font-size: 14px; font-weight: 600; color: var(--ink); margin: 0 0 12px; display: flex; align-items: center; gap: 8px; }
    .form-section-title .step {
        width: 20px; height: 20px; border-radius: 6px; background: var(--brand-soft);
        color: var(--brand); font-size: 12px; display: inline-flex; align-items: center; justify-content: center;
    }
    /* 校园地图选点 */
    .map-picker {
        position: relative; width: 100%; max-width: 720px; margin-top: 4px;
        border: 1px solid var(--line); border-radius: 12px; overflow: hidden;
        cursor: crosshair; background: #eef4ff; touch-action: none;
    }
    .map-picker img { width: 100%; display: block; user-select: none; -webkit-user-drag: none; }
    .map-pin {
        position: absolute; width: 20px; height: 20px; border-radius: 50%;
        background: #ef4444; border: 3px solid #fff;
        box-shadow: 0 1px 8px rgba(0, 0, 0, .35); transform: translate(-50%, -50%);
        pointer-events: none;
    }
    .map-pin::after {
        content: ''; position: absolute; left: 50%; top: 100%; width: 2px; height: 8px;
        background: #ef4444; transform: translateX(-50%);
    }
</style>

<div class="row g-3 justify-content-center">
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header">发布寻物 / 招领信息</div>
            <div class="card-body p-4">
                <c:if test="${not empty errMsg}">
                    <div class="alert alert-danger py-2">${errMsg}</div>
                </c:if>
                <c:if test="${not empty param.msg}">
                    <div class="alert alert-warning py-2">${param.msg}</div>
                </c:if>

                <form action="${ctx}/post/publish" method="post" enctype="multipart/form-data"
                      id="publishForm" onsubmit="return checkForm()">

                    <%-- ===== 1. 基本信息 ===== --%>
                    <div class="mb-3">
                        <div class="form-section-title"><span class="step">1</span>基本信息</div>

                        <label class="form-label">信息类型 <span class="text-danger">*</span></label>
                        <div class="d-flex gap-2 mb-3">
                            <input type="radio" class="btn-check" name="type" id="typeLost" value="0"
                                   ${empty formType or formType == '0' ? 'checked' : ''}>
                            <label class="btn btn-outline-primary flex-fill py-2" for="typeLost">&#x1F622; 寻物 · 我丢了东西</label>

                            <input type="radio" class="btn-check" name="type" id="typeFound" value="1"
                                   ${formType == '1' ? 'checked' : ''}>
                            <label class="btn btn-outline-success flex-fill py-2" for="typeFound">&#x1F64C; 招领 · 我捡到东西</label>
                        </div>

                        <label class="form-label">标题 <span class="text-danger">*</span></label>
                        <input type="text" name="title" id="title" class="form-control mb-3" required maxlength="50"
                               value="${fn:escapeXml(formTitle)}"
                               placeholder="例：在图书馆丢失黑色联想笔记本电脑一台">

                        <label class="form-label">物品分类 <span class="text-danger">*</span></label>
                        <div class="cat-picker mt-1">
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
                                <label class="cat-option">
                                    <input type="radio" name="categoryId" value="${cat.id}"
                                           ${formCategory == cat.id ? 'checked' : ''}>
                                    <span class="cat-option-inner"><span class="ico">${icon}</span>${cat.name}</span>
                                </label>
                            </c:forEach>
                        </div>

                        <label class="form-label mt-3">详细描述</label>
                        <textarea name="description" class="form-control" rows="4"
                                  placeholder="补充颜色、品牌、外观特征、丢失/拾取时间等，方便他人识别">${fn:escapeXml(formDescription)}</textarea>
                    </div>

                    <%-- ===== 2. 物品图片 ===== --%>
                    <div class="mb-4 pt-2 border-top">
                        <div class="form-section-title mt-3"><span class="step">2</span>物品图片 <span class="text-muted fw-normal" style="font-size:12px">（选填，最多 3 张）</span></div>
                        <div class="upload-grid">
                            <label class="upload-box" for="imgInput1">
                                <img id="preview0" alt="" class="d-none">
                                <span class="upload-hint" id="hint0"><span class="plus">＋</span>添加照片</span>
                                <span class="upload-size d-none" id="size0"></span>
                                <input type="file" id="imgInput1" name="image1" accept="image/*" hidden>
                            </label>
                            <label class="upload-box" for="imgInput2">
                                <img id="preview1" alt="" class="d-none">
                                <span class="upload-hint" id="hint1"><span class="plus">＋</span>添加照片</span>
                                <span class="upload-size d-none" id="size1"></span>
                                <input type="file" id="imgInput2" name="image2" accept="image/*" hidden>
                            </label>
                            <label class="upload-box" for="imgInput3">
                                <img id="preview2" alt="" class="d-none">
                                <span class="upload-hint" id="hint2"><span class="plus">＋</span>添加照片</span>
                                <span class="upload-size d-none" id="size2"></span>
                                <input type="file" id="imgInput3" name="image3" accept="image/*" hidden>
                            </label>
                        </div>
                        <div class="form-text mt-2">支持 JPG / PNG，单张不超过 10MB；大于 1.2MB 的图片会自动压缩后上传，无需手动处理。</div>
                    </div>

                    <%-- ===== 3. 位置 ===== --%>
                    <div class="mb-4 pt-2 border-top">
                        <div class="form-section-title mt-3"><span class="step">3</span>物品位置 <span class="text-danger">*</span></div>
                        <div class="input-group">
                            <input type="text" name="locationName" id="locationName" class="form-control"
                                   value="${fn:escapeXml(formLocation)}"
                                   placeholder="填写具体地点（如：图书馆三楼自习区）" required>
                            <button type="button" class="btn btn-outline-primary" onclick="locate()">&#x1F4CD; 获取当前位置</button>
                        </div>
                        <input type="hidden" name="lat" id="lat">
                        <input type="hidden" name="lng" id="lng">
                        <div class="form-text" id="locTip">点击「获取当前位置」自动记录经纬度（浏览器会询问授权）；不定位也能发布，只是不显示距离。</div>

                        <label class="form-label mt-3">在地图上标记位置 <span class="text-muted fw-normal" style="font-size:12px">（选填，点击地图即可标点）</span></label>
                        <div class="map-picker" id="mapPicker">
                            <img src="${ctx}/static/img/campus-map.jpg" id="campusMap"
                                 alt="电子科技大学成都学院生活服务区分布图" draggable="false">
                            <span class="map-pin d-none" id="mapPin"></span>
                        </div>
                        <div class="d-flex justify-content-between align-items-center mt-2 gap-2">
                            <span class="form-text m-0" id="mapTip">点击地图上的大致位置，标记物品是在哪里丢失 / 捡到的</span>
                            <button type="button" class="btn btn-sm btn-light border flex-none" onclick="clearMapPick()">清除标记</button>
                        </div>
                        <input type="hidden" name="mapX" id="mapX" value="${formMapX}">
                        <input type="hidden" name="mapY" id="mapY" value="${formMapY}">
                    </div>

                    <%-- ===== 4. 联系方式 ===== --%>
                    <div class="mb-4 pt-2 border-top">
                        <div class="form-section-title mt-3"><span class="step">4</span>联系方式 <span class="text-danger">*</span></div>
                        <input type="text" name="contact" class="form-control" required
                               value="${fn:escapeXml(formContact)}"
                               placeholder="QQ / 微信 / 手机号，便于失主或拾到者联系你">
                        <div class="form-check mt-3">
                            <input type="checkbox" class="form-check-input" name="anonymous" id="anonymous" value="1"
                                   ${formAnonymous ? 'checked' : ''}>
                            <label class="form-check-label" for="anonymous">匿名发布（列表中不展示我的昵称和头像）</label>
                        </div>
                    </div>

                    <div class="d-flex align-items-center gap-3">
                        <button type="submit" class="btn btn-primary px-4" id="submitBtn">提交发布</button>
                        <a href="${ctx}/post/list" class="btn btn-light border">返回大厅</a>
                        <span class="text-muted small">提交后进入审核，通过后公开展示</span>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%-- 右侧提示 --%>
    <div class="col-lg-3">
        <div class="card">
            <div class="card-header">&#x1F4DD; 发布建议</div>
            <div class="card-body small text-muted lh-lg">
                · 标题写清「物品 + 地点」，如“图书馆丢失黑色耳机”；<br>
                · 描述里写明颜色、品牌、明显特征，便于辨认；<br>
                · 图片越清晰，找回概率越高；<br>
                · 招领信息请不要泄露物品的关键识别特征。
            </div>
        </div>
    </div>
</div>

<script>
    /* ==================== 图片选择：自动压缩 + 预览 ==================== */
    var COMPRESS_THRESHOLD = 1.2 * 1024 * 1024;  // 超过 1.2MB 才压缩
    var MAX_SIDE = 1600;                          // 压缩后最长边
    var QUALITY = 0.82;                           // JPEG 质量
    var pending = 0;                              // 正在处理的图片数

    function fmtSize(bytes) {
        if (bytes >= 1024 * 1024) return (bytes / 1024 / 1024).toFixed(1) + 'MB';
        return Math.max(1, Math.round(bytes / 1024)) + 'KB';
    }

    function updateSubmitState() {
        var btn = document.getElementById('submitBtn');
        btn.disabled = pending > 0;
        btn.textContent = pending > 0 ? '正在处理图片…' : '提交发布';
    }

    /** 把压缩后的 File 写回 input，保证随表单一起提交 */
    function setInputFile(input, file) {
        try {
            var dt = new DataTransfer();
            dt.items.add(file);
            input.files = dt.files;
        } catch (e) {
            console.warn('浏览器不支持写回文件，将按原图上传', e);
        }
    }

    function fileToImage(file) {
        return new Promise(function (resolve, reject) {
            var url = URL.createObjectURL(file);
            var img = new Image();
            img.onload = function () { resolve({ img: img, url: url }); };
            img.onerror = function () { URL.revokeObjectURL(url); reject(new Error('图片解码失败')); };
            img.src = url;
        });
    }

    /** 浏览器端压缩：等比缩放到最长边 1600px，输出 JPEG */
    function compressImage(file) {
        if (file.size <= COMPRESS_THRESHOLD) return Promise.resolve(file);
        return fileToImage(file).then(function (res) {
            var img = res.img;
            var w = img.naturalWidth || img.width;
            var h = img.naturalHeight || img.height;
            var scale = Math.min(1, MAX_SIDE / Math.max(w, h));
            var cw = Math.max(1, Math.round(w * scale));
            var ch = Math.max(1, Math.round(h * scale));
            var canvas = document.createElement('canvas');
            canvas.width = cw;
            canvas.height = ch;
            canvas.getContext('2d').drawImage(img, 0, 0, cw, ch);
            URL.revokeObjectURL(res.url);
            return new Promise(function (resolve) {
                canvas.toBlob(function (blob) {
                    // 压缩无效（比原图还大或失败）时保留原图
                    if (!blob || blob.size >= file.size) { resolve(file); return; }
                    var base = file.name.replace(/\.(png|jpg|jpeg|webp|bmp)$/i, '');
                    resolve(new File([blob], base + '.jpg', { type: 'image/jpeg' }));
                }, 'image/jpeg', QUALITY);
            });
        }).catch(function (e) {
            console.warn('压缩失败，使用原图', e);
            return file;
        });
    }

    function handleFile(input, index) {
        var previewEl = document.getElementById('preview' + index);
        var hintEl = document.getElementById('hint' + index);
        var sizeEl = document.getElementById('size' + index);

        if (!input.files || !input.files[0]) {
            previewEl.classList.add('d-none');
            hintEl.classList.remove('d-none');
            sizeEl.classList.add('d-none');
            return;
        }

        var original = input.files[0];
        pending++;
        updateSubmitState();
        hintEl.textContent = '处理中…';

        compressImage(original).then(function (finalFile) {
            if (finalFile !== original) setInputFile(input, finalFile);
            if (finalFile.size > 10 * 1024 * 1024) {
                alert('图片过大且无法自动压缩，请换一张小于 10MB 的图片');
                input.value = '';
                previewEl.classList.add('d-none');
                hintEl.innerHTML = '<span class="plus">＋</span>添加照片';
                sizeEl.classList.add('d-none');
                return;
            }
            return fileToImage(finalFile).then(function (res) {
                previewEl.src = res.url;
                previewEl.classList.remove('d-none');
                hintEl.classList.add('d-none');
                sizeEl.classList.remove('d-none');
                sizeEl.textContent = finalFile !== original
                    ? fmtSize(original.size) + ' → ' + fmtSize(finalFile.size)
                    : fmtSize(finalFile.size);
            });
        }).finally(function () {
            pending--;
            updateSubmitState();
        });
    }

    [1, 2, 3].forEach(function (n, idx) {
        var input = document.getElementById('imgInput' + n);
        if (input) input.addEventListener('change', function () { handleFile(input, idx); });
    });

    /* ==================== LBS：Geolocation 获取经纬度 ==================== */
    function locate() {
        if (!navigator.geolocation) {
            alert('当前浏览器不支持定位，请手动填写地点');
            return;
        }
        var tip = document.getElementById('locTip');
        tip.textContent = '正在获取定位…';
        navigator.geolocation.getCurrentPosition(
            function (pos) {
                var lat = pos.coords.latitude.toFixed(6);
                var lng = pos.coords.longitude.toFixed(6);
                document.getElementById('lat').value = lat;
                document.getElementById('lng').value = lng;
                tip.textContent = '已记录位置：' + lat + ', ' + lng + '（信息将按距离展示）';
            },
            function (err) {
                tip.textContent = '定位失败（' + err.message + '），请手动填写地点；不定位也能正常发布。';
            },
            { timeout: 5000 }
        );
    }

    /* ==================== 校园地图选点（相对百分比坐标） ==================== */
    (function () {
        var box = document.getElementById('mapPicker');
        var pin = document.getElementById('mapPin');
        if (!box || !pin) return;
        var dragging = false;

        function applyPoint(clientX, clientY) {
            var rect = box.getBoundingClientRect();
            var x = ((clientX - rect.left) / rect.width) * 100;
            var y = ((clientY - rect.top) / rect.height) * 100;
            x = Math.max(0, Math.min(100, x));
            y = Math.max(0, Math.min(100, y));
            document.getElementById('mapX').value = x.toFixed(2);
            document.getElementById('mapY').value = y.toFixed(2);
            showPin();
            document.getElementById('mapTip').textContent =
                '已标记位置（横向 ' + Math.round(x) + '%，纵向 ' + Math.round(y) + '%），如需修改可重新点击';
        }

        function showPin() {
            var x = parseFloat(document.getElementById('mapX').value || '');
            var y = parseFloat(document.getElementById('mapY').value || '');
            if (isNaN(x) || isNaN(y)) { pin.classList.add('d-none'); return; }
            pin.style.left = x + '%';
            pin.style.top = y + '%';
            pin.classList.remove('d-none');
        }

        box.addEventListener('mousedown', function (e) {
            dragging = true;
            applyPoint(e.clientX, e.clientY);
        });
        box.addEventListener('mousemove', function (e) {
            if (dragging) applyPoint(e.clientX, e.clientY);
        });
        document.addEventListener('mouseup', function () { dragging = false; });

        // 触摸屏：按住地图拖动标记
        box.addEventListener('touchstart', function (e) {
            if (e.touches.length) applyPoint(e.touches[0].clientX, e.touches[0].clientY);
            e.preventDefault();
        }, { passive: false });
        box.addEventListener('touchmove', function (e) {
            if (e.touches.length) applyPoint(e.touches[0].clientX, e.touches[0].clientY);
            e.preventDefault();
        }, { passive: false });

        // 发布失败回填时恢复红点
        showPin();
    })();

    function clearMapPick() {
        document.getElementById('mapX').value = '';
        document.getElementById('mapY').value = '';
        document.getElementById('mapPin').classList.add('d-none');
        document.getElementById('mapTip').textContent = '点击地图上的大致位置，标记物品是在哪里丢失 / 捡到的';
    }

    /* ==================== 提交校验 ==================== */
    function checkForm() {
        var title = document.getElementById('title').value.trim();
        if (!title) {
            alert('请填写标题');
            document.getElementById('title').focus();
            return false;
        }
        var cat = document.querySelector('input[name="categoryId"]:checked');
        if (!cat) {
            alert('请选择物品分类');
            return false;
        }
        if (pending > 0) {
            alert('图片还在处理中，请稍候再提交');
            return false;
        }
        var btn = document.getElementById('submitBtn');
        btn.disabled = true;
        btn.textContent = '提交中…';
        return true;
    }
</script>

<%@ include file="common/footer.jsp" %>
