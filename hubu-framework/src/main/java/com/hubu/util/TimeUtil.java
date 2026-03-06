package com.hubu.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 日期工具类
 */
public final class TimeUtil {

    /**
     * 计算两个LocalDateTime之间的总秒数
     * @param start 开始时间
     * @param end 结束时间
     * @return 秒数差（如果end在start之前，返回负数）
     */
    public static long getTotalSeconds(LocalDateTime start, LocalDateTime end) {
        validateParams(start, end);
        return Duration.between(start, end).getSeconds();
    }
    /**
     * 计算两个LocalDateTime之间的总分钟数
     * @param start 开始时间
     * @param end 结束时间
     * @return 分钟数差（如果end在start之前，返回负数）
     */
    public static long getTotalMinutes(LocalDateTime start, LocalDateTime end) {
        validateParams(start, end);
        return Duration.between(start, end).toMinutes();
    }

    /**
     * 计算两个LocalDateTime之间的总小时数
     * @param start 开始时间
     * @param end 结束时间
     * @return 小时数差（如果end在start之前，返回负数）
     */
    public static long getTotalHours(LocalDateTime start, LocalDateTime end) {
        validateParams(start, end);
        return Duration.between(start, end).toHours();
    }

    /**
     * 计算两个LocalDateTime之间的总天数
     * @param start 开始时间
     * @param end 结束时间
     * @return 天数差（如果end在start之前，返回负数）
     */
    public static long getTotalDays(LocalDateTime start, LocalDateTime end) {
        validateParams(start, end);
        return Duration.between(start, end).toDays();
    }

    /**
     * 计算两个LocalDateTime之间的详细时间差
     * @param start 开始时间
     * @param end 结束时间
     * @return 包含天、时、分、秒的Map集合
     */
    public static Map<String, Long> getDetailedInterval(LocalDateTime start, LocalDateTime end) {
        validateParams(start, end);

        Duration duration = Duration.between(start, end);
        long totalSeconds = duration.getSeconds();

        // 处理负数情况（end在start之前）
        boolean isNegative = totalSeconds < 0;
        totalSeconds = Math.abs(totalSeconds);

        long days = totalSeconds / 86400;
        long remainingSeconds = totalSeconds % 86400;

        long hours = remainingSeconds / 3600;
        remainingSeconds %= 3600;

        long minutes = remainingSeconds / 60;
        long seconds = remainingSeconds % 60;

        // 如果是负数，将所有值转为负数
        if (isNegative) {
            days = -days;
            hours = -hours;
            minutes = -minutes;
            seconds = -seconds;
        }

        Map<String, Long> result = new HashMap<>(4);
        result.put("days", days);
        result.put("hours", hours);
        result.put("minutes", minutes);
        result.put("seconds", seconds);

        return result;
    }

    /**
     * 格式化显示两个LocalDateTime之间的时间差
     * @param start 开始时间
     * @param end 结束时间
     * @return 格式化的时间差字符串，如"2天3小时45分钟12秒"
     */
    public static String formatInterval(LocalDateTime start, LocalDateTime end) {
        Map<String, Long> interval = getDetailedInterval(start, end);

        long days = interval.get("days");
        long hours = interval.get("hours");
        long minutes = interval.get("minutes");
        long seconds = interval.get("seconds");

        // 处理负数情况
        String prefix = "";
        if (days < 0 || hours < 0 || minutes < 0 || seconds < 0) {
            prefix = "-";
            days = Math.abs(days);
            hours = Math.abs(hours);
            minutes = Math.abs(minutes);
            seconds = Math.abs(seconds);
        }

        StringBuilder sb = new StringBuilder(prefix);

        if (days > 0) {
            sb.append(days).append("天");
        }
        if (hours > 0) {
            sb.append(hours).append("小时");
        }
        if (minutes > 0) {
            sb.append(minutes).append("分钟");
        }
        sb.append(seconds).append("秒");

        return sb.toString();
    }


    // 私有构造函数，防止实例化
    private static void  validateParams(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("LocalDateTime参数不能为null");
        }
    }


    public static void main(String[] args)  throws Exception {
        LocalDateTime start = LocalDateTime.of(2025, 9, 1, 10, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 9, 3, 13, 30, 45);

        System.out.println("总秒数: " + TimeUtil.getTotalSeconds(start, end));
        System.out.println("总分钟数: " + TimeUtil.getTotalMinutes(start, end));
        System.out.println("详细时间差: " + TimeUtil.getDetailedInterval(start, end));
        System.out.println("格式化显示: " + TimeUtil.formatInterval(start, end));

        LocalDateTime now = LocalDateTime.now();
        Thread.sleep(5000);

        System.out.println("详细时间差: " + TimeUtil.getTotalSeconds(now,  LocalDateTime.now()));
    }

}
