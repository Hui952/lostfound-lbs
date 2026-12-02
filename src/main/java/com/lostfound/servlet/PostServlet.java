package com.lostfound.servlet;

import com.lostfound.dao.CategoryDao;
import com.lostfound.dao.ClaimDao;
import com.lostfound.dao.CommentDao;
import com.lostfound.dao.FavoriteDao;
import com.lostfound.dao.NoticeDao;
import com.lostfound.dao.PostDao;
import com.lostfound.entity.Post;
import com.lostfound.entity.User;
import com.lostfound.util.PageBean;
import com.lostfound.util.UploadUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 帖子 Servlet：发布、列表（距离排序/搜索/筛选）、详情、删除、收藏
 *
 * 路由映射：/post/*
 * 参数 action：list / detail / publish / delete / favorite
 *
 * LBS 说明：
 *   - 发布时经纬度由前端浏览器 Geolocation 获取，作为隐藏字段随表单提交；
 *   - 列表查询时前端同样用 Geolocation 获取当前用户位置，通过 URL 参数
 *     userLat / userLng 传给后端，由 SQL 中的球面距离公式计算并按距离排序。
 */
@WebServlet("/post/*")
// 单张图片上限 10MB、整个请求上限 32MB（支持手机原图直接上传；
// 前端 publish.jsp 会自动把大图压缩到 ~1MB，这里是服务端兜底）
@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 32 * 1024 * 1024)
public class PostServlet extends HttpServlet {

    private final PostDao postDao = new PostDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final CommentDao commentDao = new CommentDao();
    private final FavoriteDao favoriteDao = new FavoriteDao();
    private final ClaimDao claimDao = new ClaimDao();
    private final NoticeDao noticeDao = new NoticeDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        switch (action) {
            case "list":
                list(request, response);
                break;
            case "detail":
                detail(request, response);
                break;
            case "publish":
                // 进入发布页（GET 渲染表单）
                showPublishPage(request, response);
                break;
            case "delete":
                delete(request, response);
                break;
            case "favorite":
                favorite(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/post/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) {
            action = "";
        }
        action = action.replace("/", "");
        if ("publish".equals(action)) {
            publish(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/post/list");
        }
    }

    /* ==================== 信息列表（LBS距离排序 + 搜索筛选） ==================== */

    private void list(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. 读取查询条件
        String typeStr = request.getParameter("type");
        String categoryStr = request.getParameter("categoryId");
        String keyword = request.getParameter("keyword");
        String sort = request.getParameter("sort");
        String pageStr = request.getParameter("page");
        String latStr = request.getParameter("userLat");
        String lngStr = request.getParameter("userLng");

        Integer type = null;
        if ("0".equals(typeStr) || "1".equals(typeStr)) {
            type = Integer.parseInt(typeStr);
        }
        Integer categoryId = null;
        if (categoryStr != null && !categoryStr.isEmpty() && !"0".equals(categoryStr)) {
            categoryId = Integer.parseInt(categoryStr);
        }
        if (sort == null || sort.isEmpty()) {
            sort = "distance"; // 默认按距离就近排序
        }
        Double userLat = null;
        Double userLng = null;
        try {
            if (latStr != null && lngStr != null && !latStr.isEmpty() && !lngStr.isEmpty()) {
                userLat = Double.parseDouble(latStr);
                userLng = Double.parseDouble(lngStr);
            }
        } catch (NumberFormatException ignored) {
            // 经纬度解析失败则忽略，按时间排序
        }

        // 2. 分页
        int page = 1;
        try {
            page = Integer.parseInt(pageStr);
        } catch (NumberFormatException ignored) {
        }
        PageBean<Post> pageBean = new PageBean<>();
        pageBean.setCurrentPage(page);
        pageBean.setPageSize(10);

        // 3. 查询
        pageBean.setTotalCount(postDao.count(type, categoryId, keyword, null));
        pageBean.calcTotalPage();
        List<Post> postList = postDao.findPage(type, categoryId, keyword, sort,
                userLat, userLng, null, pageBean.getOffset(), pageBean.getPageSize());

        // 4. 附带数据：全部分类（筛选下拉框）、当前用户收藏状态
        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("loginUser");
        Integer userId = (user == null) ? null : user.getId();
        for (Post p : postList) {
            if (userId != null) {
                p.setFavorited(favoriteDao.exists(userId, p.getId()));
            }
        }

        request.setAttribute("postList", postList);
        request.setAttribute("pageBean", pageBean);
        request.setAttribute("categories", categoryDao.listAll());
        // 首页右侧展示最新公告（取前3条）
        request.setAttribute("notices", noticeDao.listAll());
        // 回显筛选条件
        request.setAttribute("curType", typeStr == null ? "" : typeStr);
        request.setAttribute("curCategory", categoryStr == null ? "" : categoryStr);
        request.setAttribute("curKeyword", keyword == null ? "" : keyword);
        request.setAttribute("curSort", sort);
        request.setAttribute("curLat", latStr == null ? "" : latStr);
        request.setAttribute("curLng", lngStr == null ? "" : lngStr);

        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    /* ==================== 帖子详情 ==================== */

    private void detail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/post/list");
            return;
        }

        Post post = postDao.findById(id);
        String ctx = request.getContextPath();
        if (post == null || post.getStatus() == PostDao.STATUS_DELETED) {
            response.sendRedirect(ctx + "/post/list?msg=" + URLEncoder.encode("帖子不存在或已删除", "UTF-8"));
            return;
        }
        // 待审核帖子仅作者本人可见（他人看到提示）
        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("loginUser");
        Integer userId = (user == null) ? null : user.getId();
        if (post.getStatus() == PostDao.STATUS_PENDING
                && (userId == null || !userId.equals(post.getUserId()))) {
            response.sendRedirect(ctx + "/post/list?msg=" + URLEncoder.encode("该帖子正在审核中", "UTF-8"));
            return;
        }

        // 帖子附带数据
        request.setAttribute("post", post);
        request.setAttribute("comments", commentDao.findByPostId(id));

        // 收藏状态（已登录才判断）
        boolean isFavorite = userId != null && favoriteDao.exists(userId, id);
        request.setAttribute("isFavorite", isFavorite);

        // 认领申请列表：仅发布人本人可见
        if (userId != null && userId.equals(post.getUserId())) {
            request.setAttribute("claims", claimDao.findByPostId(id));
        }
        // 当前用户在该帖子上提交过的认领申请记录
        if (userId != null) {
            List<com.lostfound.entity.Claim> all = claimDao.findByApplicant(userId);
            List<com.lostfound.entity.Claim> mine = new java.util.ArrayList<>();
            for (com.lostfound.entity.Claim c : all) {
                if (c.getPostId().equals(id)) {
                    mine.add(c);
                }
            }
            if (!mine.isEmpty()) {
                request.setAttribute("myClaims", mine);
            }
        }

        request.getRequestDispatcher("/post_detail.jsp").forward(request, response);
    }

    /* ==================== 发布帖子（GET 表单页） ==================== */

    private void showPublishPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categories", categoryDao.listAll());
        request.getRequestDispatcher("/publish.jsp").forward(request, response);
    }

    /* ==================== 发布帖子（POST 处理） ==================== */

    private void publish(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");
        String ctx = request.getContextPath();

        // 0. multipart 解析兜底：图片超过容器限制时 Tomcat 解析 multipart 会失败，
        //    此时所有表单参数（包括标题）都读不到，会被误判为“未填标题”。
        //    这里提前触发解析并捕获异常，给出准确提示，避免误导用户。
        boolean multipart = request.getContentType() != null
                && request.getContentType().toLowerCase().startsWith("multipart/");
        if (multipart) {
            try {
                request.getParts();
            } catch (IllegalStateException | ServletException | IOException e) {
                publishError(request, response, "图片超出大小限制，请压缩后重新上传（单张不超过 10MB）");
                return;
            }
        }

        // 1. 读取表单参数
        String typeStr = request.getParameter("type");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String categoryStr = request.getParameter("categoryId");
        String locationName = request.getParameter("locationName");
        String contact = request.getParameter("contact");
        String anonymousStr = request.getParameter("anonymous");
        String latStr = request.getParameter("lat");
        String lngStr = request.getParameter("lng");
        // 地图选点（校园分布图上的相对百分比坐标，由 publish.jsp 点击底图产生）
        String mapXStr = request.getParameter("mapX");
        String mapYStr = request.getParameter("mapY");

        // 2. 基本校验（失败时回到发布页，保留已填内容，避免用户重填）
        if (title == null || title.trim().isEmpty()) {
            publishError(request, response, "请填写标题");
            return;
        }
        if (!"0".equals(typeStr) && !"1".equals(typeStr)) {
            publishError(request, response, "请选择寻物或招领类型");
            return;
        }
        if (categoryStr == null || categoryStr.isEmpty() || "0".equals(categoryStr)) {
            publishError(request, response, "请选择物品分类");
            return;
        }

        // 3. 组装 Post 对象
        Post post = new Post();
        post.setUserId(user.getId());
        post.setType(Integer.parseInt(typeStr));
        post.setTitle(title.trim());
        post.setDescription(description == null ? "" : description.trim());
        post.setCategoryId(Integer.parseInt(categoryStr));
        post.setLocationName(locationName == null ? "" : locationName.trim());
        post.setContact(contact == null ? "" : contact.trim());
        post.setAnonymous("1".equals(anonymousStr) ? 1 : 0);
        // 经纬度：浏览器 Geolocation 获取的隐藏字段（可能为空，允许手动只填地点）
        try {
            if (latStr != null && lngStr != null && !latStr.isEmpty() && !lngStr.isEmpty()) {
                post.setLat(Double.parseDouble(latStr));
                post.setLng(Double.parseDouble(lngStr));
            }
        } catch (NumberFormatException ignored) {
            // 经纬度非法则不入库
        }

        // 地图选点：只接受 0-100 的百分比，非法值忽略
        try {
            if (mapXStr != null && mapYStr != null && !mapXStr.isEmpty() && !mapYStr.isEmpty()) {
                double mx = Double.parseDouble(mapXStr);
                double my = Double.parseDouble(mapYStr);
                if (mx >= 0 && mx <= 100 && my >= 0 && my <= 100) {
                    post.setMapX(mx);
                    post.setMapY(my);
                }
            }
        } catch (NumberFormatException ignored) {
        }

        // 4. 图片上传（最多3张，均保存到本地文件夹）
        //    说明：只有 multipart/form-data 请求才有 Part 对象；
        //    非 multipart 请求（如接口直调）跳过图片处理，避免 getPart() 抛异常。
        if (multipart) {
            try {
                post.setImage1(UploadUtil.saveImage(request.getPart("image1")));
                post.setImage2(UploadUtil.saveImage(request.getPart("image2")));
                post.setImage3(UploadUtil.saveImage(request.getPart("image3")));
            } catch (IllegalArgumentException e) {
                publishError(request, response, e.getMessage());
                return;
            }
        }

        // 5. 入库（默认状态：待审核，管理员审核通过后展示）
        int postId = postDao.insert(post);
        response.sendRedirect(ctx + "/post/detail?id=" + postId + "&msg="
                + URLEncoder.encode("发布成功，等待管理员审核", "UTF-8"));
    }

    /* ==================== 删除自己的帖子（逻辑删除） ==================== */

    private void delete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");
        String ctx = request.getContextPath();

        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/post/list");
            return;
        }

        Post post = postDao.findById(id);
        if (post == null) {
            response.sendRedirect(ctx + "/post/list");
            return;
        }
        // 只能删除自己的帖子（管理员可删任意帖子由 AdminPostServlet 处理）
        if (!post.getUserId().equals(user.getId())) {
            response.sendRedirect(ctx + "/post/list?msg=" + URLEncoder.encode("只能删除自己发布的帖子", "UTF-8"));
            return;
        }
        postDao.updateStatus(id, PostDao.STATUS_DELETED);
        response.sendRedirect(ctx + "/user/profile?tab=posts&msg=" + URLEncoder.encode("帖子已删除", "UTF-8"));
    }

    /* ==================== 收藏 / 取消收藏 ==================== */

    private void favorite(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("loginUser");
        String ctx = request.getContextPath();

        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendRedirect(ctx + "/post/list");
            return;
        }

        boolean exists = favoriteDao.exists(user.getId(), id);
        if (exists) {
            favoriteDao.delete(user.getId(), id); // 取消收藏
        } else {
            favoriteDao.insert(user.getId(), id); // 收藏
        }
        response.sendRedirect(ctx + "/post/detail?id=" + id);
    }

    /* ==================== 发布页错误回显（保留已填内容） ==================== */

    /**
     * 发布失败时回到发布页：显示错误提示，并把用户已填的内容回填，避免重新填写。
     * 注意：若 multipart 解析本身失败（图片超限），参数会读不到，此时只显示提示。
     */
    private void publishError(HttpServletRequest request, HttpServletResponse response, String msg)
            throws ServletException, IOException {
        request.setAttribute("errMsg", msg);
        request.setAttribute("categories", categoryDao.listAll());
        request.setAttribute("formTitle", nvl(request.getParameter("title")));
        request.setAttribute("formDescription", nvl(request.getParameter("description")));
        request.setAttribute("formLocation", nvl(request.getParameter("locationName")));
        request.setAttribute("formContact", nvl(request.getParameter("contact")));
        request.setAttribute("formCategory", nvl(request.getParameter("categoryId")));
        request.setAttribute("formType", nvl(request.getParameter("type")));
        request.setAttribute("formAnonymous", "1".equals(request.getParameter("anonymous")));
        // 地图选点回填
        request.setAttribute("formMapX", nvl(request.getParameter("mapX")));
        request.setAttribute("formMapY", nvl(request.getParameter("mapY")));
        request.getRequestDispatcher("/publish.jsp").forward(request, response);
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }
}
