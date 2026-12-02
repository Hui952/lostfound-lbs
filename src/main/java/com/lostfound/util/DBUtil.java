package com.lostfound.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库连接工具类
 *
 * 功能：
 * 1. 从类路径下的 db.properties 读取数据库连接配置（驱动、URL、账号、密码）
 * 2. 提供获取连接 / 释放资源的方法
 * 3. 提供图片上传目录路径
 *
 * 注意：部署前请修改 src/main/resources/db.properties 中的
 *       db.username / db.password / upload.path 为你本机的配置。
 */
public class DBUtil {

    /** 数据库驱动类名 */
    private static String driver;
    /** 数据库连接地址 */
    private static String url;
    /** 数据库用户名 */
    private static String username;
    /** 数据库密码 */
    private static String password;
    /** 图片上传保存目录 */
    private static String uploadPath;

    static {
        try {
            // 读取配置文件 db.properties（位于 classpath 根目录）
            InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            Properties prop = new Properties();
            if (in == null) {
                throw new RuntimeException("未找到 db.properties 配置文件，请检查 src/main/resources 目录");
            }
            prop.load(in);
            in.close();

            driver = prop.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            url = prop.getProperty("db.url",
                    "jdbc:mysql://localhost:3306/lostfound?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8");
            username = prop.getProperty("db.username", "root");
            password = prop.getProperty("db.password", "");
            uploadPath = prop.getProperty("upload.path", "D:/lostfound_upload");

            // 注册数据库驱动
            Class.forName(driver);
        } catch (Exception e) {
            // 初始化失败直接抛出，避免后续使用空配置
            throw new ExceptionInInitializerError("数据库配置加载失败: " + e.getMessage());
        }
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 释放数据库资源（ResultSet -> Statement -> Connection）
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (stmt != null) {
            try { stmt.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    /**
     * 释放数据库资源（Statement -> Connection）
     */
    public static void close(Statement stmt, Connection conn) {
        close(null, stmt, conn);
    }

    /**
     * 获取图片上传保存目录（绝对路径）
     */
    public static String getUploadPath() {
        return uploadPath;
    }
}
