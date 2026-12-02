package com.lostfound.util;

import javax.servlet.http.Part;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * 图片上传工具类（保存到本地文件夹，不使用云存储）
 *
 * 使用 Servlet 3.0 的 Part API 处理文件上传（Tomcat 8+ 内置支持，无需额外 jar）。
 * 上传流程：
 *   1. 校验文件类型与大小；
 *   2. 生成 UUID 文件名防止重名与路径注入；
 *   3. 保存到 db.properties 中 upload.path 指定的本地目录；
 *   4. 返回可访问的相对路径（/pic/文件名），图片由 PicServlet 提供访问。
 */
public class UploadUtil {

    /** 允许的图片扩展名（小写） */
    private static final String[] ALLOWED_EXTS = {"jpg", "jpeg", "png", "gif", "webp", "bmp"};

    /** 最大图片大小：10MB（前端会自动压缩大图，这里是服务端兜底上限） */
    private static final long MAX_SIZE = 10 * 1024 * 1024;

    /**
     * 保存一张上传的图片
     *
     * @param part 表单中 name 对应的 Part 对象
     * @return 可访问的相对路径（如 /pic/xxxx.jpg）；未选择文件时返回 null
     * @throws IOException        读写失败
     * @throws IllegalArgumentException 类型或大小不合法
     */
    public static String saveImage(Part part) throws IOException, IllegalArgumentException {
        if (part == null || part.getSize() <= 0) {
            // 用户没有选择图片
            return null;
        }

        // 1. 校验文件大小
        if (part.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("单张图片不能超过 10MB");
        }

        // 2. 从文件名中提取扩展名并校验类型
        String submittedFileName = part.getSubmittedFileName();
        if (submittedFileName == null || submittedFileName.isEmpty()) {
            throw new IllegalArgumentException("未获取到文件名");
        }
        String ext = "";
        int dot = submittedFileName.lastIndexOf('.');
        if (dot >= 0) {
            ext = submittedFileName.substring(dot + 1).toLowerCase();
        }
        boolean allowed = false;
        for (String e : ALLOWED_EXTS) {
            if (e.equals(ext)) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            throw new IllegalArgumentException("仅支持 jpg/jpeg/png/gif/webp/bmp 格式图片");
        }

        // 3. 生成唯一文件名（UUID），避免重名覆盖
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        // 4. 确保上传目录存在（不存在则自动创建）
        File uploadDir = new File(DBUtil.getUploadPath());
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                throw new IOException("上传目录创建失败: " + uploadDir.getAbsolutePath());
            }
        }

        // 5. 写入文件
        File dest = new File(uploadDir, fileName);
        try (InputStream in = part.getInputStream();
             FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();
        }

        // 6. 返回相对访问路径（由 PicServlet 映射 /pic/* 提供读取）
        return "/pic/" + fileName;
    }

    /**
     * 删除本地图片文件（帖子删除/更换图片时调用）
     *
     * @param picPath 图片相对路径（/pic/xxx.jpg），可为 null 或空
     */
    public static void deleteImage(String picPath) {
        if (picPath == null || picPath.isEmpty()) {
            return;
        }
        // 去掉 /pic/ 前缀，得到文件名
        String fileName = picPath.substring(picPath.lastIndexOf('/') + 1);
        File file = new File(DBUtil.getUploadPath(), fileName);
        if (file.exists() && file.isFile()) {
            boolean deleted = file.delete();
            if (!deleted) {
                System.err.println("图片删除失败: " + file.getAbsolutePath());
            }
        }
    }
}
