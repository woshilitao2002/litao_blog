package com.litao.utils;

import cn.dev33.satoken.secure.BCrypt;

/**
 * 密码工具类（基于 Sa-Token 内置 BCrypt）
 */
public class PasswordUtil {

    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean verifyPassword(String rawPassword, String hashedPassword) {
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
