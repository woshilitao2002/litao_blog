package com.litao.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {
    // 创建BCryptPasswordEncoder实例
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    // 方法用于对密码进行哈希
    public static String hashPassword(String password) {
        return passwordEncoder.encode(password); // 生成密码哈希
    }
    //验证密码是否正确
    public static boolean verifyPassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword); // 验证密码
    }

}
