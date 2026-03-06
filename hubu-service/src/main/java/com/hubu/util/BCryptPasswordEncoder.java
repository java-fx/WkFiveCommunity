package com.hubu.util;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.SecureRandom;

/**
 * BCrypt密码加密工具类
 * 实现Spring Security的PasswordEncoder接口，可直接集成到Security框架中
 */
public  class BCryptPasswordEncoder implements PasswordEncoder {

    private final int strength;
    private final SecureRandom random;

    /**
     * 默认构造函数，使用默认强度10
     */
    public BCryptPasswordEncoder() {
        this(-1);
    }

    /**
     * 自定义强度的构造函数
     * @param strength 加密强度，范围4-31，值越大加密越慢但安全性越高
     */
    public BCryptPasswordEncoder(int strength) {
        this(strength, null);
    }

    /**
     * 自定义强度和随机数生成器的构造函数
     * @param strength 加密强度
     * @param random 随机数生成器
     */
    public BCryptPasswordEncoder(int strength, SecureRandom random) {
        if (strength != -1 && (strength < 4 || strength > 31)) {
            throw new IllegalArgumentException("加密强度必须在4-31之间");
        }
        this.strength = strength == -1 ? 10 : strength;
        this.random = random;
    }

    /**
     * 对原始密码进行加密
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    @Override
    public String encode(CharSequence rawPassword) {
        String salt;
        if (random != null) {
            salt = org.mindrot.jbcrypt.BCrypt.gensalt(strength, random);
        } else {
            salt = org.mindrot.jbcrypt.BCrypt.gensalt(strength);
        }
        return org.mindrot.jbcrypt.BCrypt.hashpw(rawPassword.toString(), salt);
    }

    /**
     * 验证原始密码与加密密码是否匹配
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (encodedPassword == null || encodedPassword.isEmpty()) {
            return false;
        }
        return org.mindrot.jbcrypt.BCrypt.checkpw(rawPassword.toString(), encodedPassword);
    }

    /**
     * 判断密码是否需要重新加密（强度变化时使用）
     * @param encodedPassword 已加密的密码
     * @return 是否需要重新加密
     */
    @Override
    public boolean upgradeEncoding(String encodedPassword) {
        if (encodedPassword == null || encodedPassword.isEmpty()) {
            return false;
        }
        // 解析当前加密强度
        int currentStrength = !org.mindrot.jbcrypt.BCrypt.gensalt().isEmpty() ?
                Integer.parseInt(encodedPassword.substring(4, 6)) : -1;
        // 如果当前强度与配置强度不同，则需要重新加密
        return currentStrength != strength;
    }


    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String pwd1 = new BCryptPasswordEncoder().encode("12345");
        String pwd2 = new BCryptPasswordEncoder().encode("12345");
        System.out.println(pwd1);
        System.out.println(pwd2);
        System.out.println(encoder.matches("12345", "$2a$10$P52Y9S9yA7ce1BItr5R67Ou5cMHxystUmfMuAHWXJk4nu9VbgNipi"));
    }

}
