package com.lostfound.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码加密工具类（MD5）
 *
 * 说明：
 * - 注册时对用户输入的密码做 MD5 加密后存入数据库；
 * - 登录时对输入密码做同样加密，再与数据库中的密文比对；
 * - 数据库中的初始管理员密码 admin123 对应的 MD5 为：
 *   0192023a7bbd73250516f069df18b500
 *
 * 注意：MD5 为课程项目简单方案。生产环境建议使用 BCrypt 等加盐算法，
 * 替换本类的 md5 实现即可，不影响其他代码。
 */
public class PasswordUtil {

    /**
     * 对明文密码进行 MD5 加密
     *
     * @param password 明文密码
     * @return 32位小写MD5字符串
     */
    public static String md5(String password) {
        if (password == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("MD5 加密失败", e);
        }
    }
}
