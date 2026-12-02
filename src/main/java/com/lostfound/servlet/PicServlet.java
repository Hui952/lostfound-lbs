package com.lostfound.servlet;

import com.lostfound.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 图片访问 Servlet
 *
 * 路由映射：/pic/*
 * 说明：上传的图片保存在本地文件夹（db.properties 的 upload.path），
 *       本 Servlet 负责把这些图片以 HTTP 方式输出给浏览器。
 *
 * 安全措施：
 *   1. 文件名只允许 字母/数字/点（UUID 文件名格式），杜绝路径穿越；
 *   2. 文件不存在时返回 404。
 */
@WebServlet("/pic/*")
public class PicServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        // 1. 从 URL 中提取文件名：/pic/xxx.jpg -> xxx.jpg
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String fileName = pathInfo.substring(1); // 去掉开头的 "/"

        // 2. 校验文件名：只允许字母、数字、点（防路径穿越 ../）
        if (!fileName.matches("[A-Za-z0-9._-]+")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // 3. 定位文件并输出
        File file = new File(DBUtil.getUploadPath(), fileName);
        if (!file.exists() || !file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // 4. 按扩展名设置 Content-Type
        String ext = "";
        int dot = fileName.lastIndexOf('.');
        if (dot >= 0) {
            ext = fileName.substring(dot + 1).toLowerCase();
        }
        String contentType = "application/octet-stream";
        switch (ext) {
            case "jpg": case "jpeg": contentType = "image/jpeg"; break;
            case "png": contentType = "image/png"; break;
            case "gif": contentType = "image/gif"; break;
            case "webp": contentType = "image/webp"; break;
            case "bmp": contentType = "image/bmp"; break;
            default: break;
        }
        response.setContentType(contentType);
        // 禁止浏览器缓存图片（图片可能被删除/替换）
        response.setHeader("Cache-Control", "no-store");

        // 5. 文件流输出
        try (FileInputStream in = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.flush();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}
