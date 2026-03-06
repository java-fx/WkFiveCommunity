package com.hubu.util;

import java.util.regex.Pattern;

/**
 * 路径标准化工具类
 * 核心功能：将路径中的 \\、\\\\ 等反斜杠统一转为 /，并合并多余的 /（保留URL协议头的 //）
 */
public final class PathNormalizer {
    // 匹配URL协议头（http://、https://、ftp://等）的正则
    private static final Pattern URL_PROTOCOL_PATTERN = Pattern.compile("^([a-zA-Z]+://)");
    // 匹配多个连续正斜杠（非协议头的//）
    private static final Pattern MULTIPLE_SLASH_PATTERN = Pattern.compile("(?<!:)//+");

    /**
     * 私有构造器，禁止实例化
     */
    private PathNormalizer() {
        throw new UnsupportedOperationException("工具类不允许实例化");
    }

    /**
     * 核心方法：标准化路径
     * @param path 原始路径（支持null、空字符串、URL、本地路径）
     * @return 标准化后的路径：\\/\\\\ → /，合并多余/，保留URL协议头的//
     */
    public static String normalize(String path) {
        // 1. 处理null/空字符串
        if (path == null || path.trim().isEmpty()) {
            return path == null ? null : path.trim();
        }

        String normalized = path;
        // 2. 将所有反斜杠（\、\\、\\\\）替换为正斜杠/
        normalized = normalized.replaceAll("\\\\+", "/");
        // 3. 合并多余的正斜杠（保留URL协议头的//，如http://）
        normalized = MULTIPLE_SLASH_PATTERN.matcher(normalized).replaceAll("/");

        return normalized;
    }

    /**
     * 重载方法：标准化路径并指定是否保留末尾的/
     * @param path 原始路径
     * @param keepTrailingSlash 是否保留末尾的/（如路径是文件夹时可能需要）
     * @return 标准化后的路径
     */
    public static String normalize(String path, boolean keepTrailingSlash) {
        String normalized = normalize(path);
        if (normalized == null) {
            return null;
        }
        // 处理末尾/
        if (keepTrailingSlash) {
            if (!normalized.endsWith("/")) {
                normalized += "/";
            }
        } else {
            normalized = normalized.replaceAll("/$", "");
        }
        return normalized;
    }

    /**
     * 判断路径是否为URL（http/https/ftp等协议开头）
     * @param path 路径
     * @return 是否为URL
     */
    public static boolean isUrl(String path) {
        if (path == null) {
            return false;
        }
        return URL_PROTOCOL_PATTERN.matcher(path).find();
    }

    // 测试用例（可直接运行验证）
    public static void main(String[] args) {
        // 测试场景1：本地路径（含\\\\、\\）
        String localPath1 = "d://test/usr/xj-data\\class_style\\1\\\\01e13420-6a0a-45c4-9ee6-64cecbc30b67.pdf";
        String normalizedLocal1 = PathNormalizer.normalize(localPath1);
        // 输出：d://test/usr/xj-data/class_style/1/01e13420-6a0a-45c4-9ee6-64cecbc30b67.pdf

        // 测试场景2：本地路径（纯反斜杠）
        String localPath2 = "C:\\Program Files\\Java\\\\jdk1.8\\bin\\";
        String normalizedLocal2 = PathNormalizer.normalize(localPath2, false);
        // 输出：C:/Program Files/Java/jdk1.8/bin

        // 测试场景3：URL（含多余//）
        String url = "https://picsum.photos/id/1005//120//120";
        String normalizedUrl = PathNormalizer.normalize(url);
        // 输出：https://picsum.photos/id/1005/120/120

        // 测试场景4：空值/空字符串

        // 测试场景5：结合List.contains的使用示例
        java.util.List<String> pathList = new java.util.ArrayList<>();
        pathList.add("https://picsum.photos/id/1005/120/120");
        pathList.add("d://test/usr/xj-data\\class_style\\1\\\\dcb28363-a4dc-4ef5-a767-e792aa1ee5e0.pdf");
        pathList.add("d://test/usr/xj-data\\class_style\\1\\\\01e13420-6a0a-45c4-9ee6-64cecbc30b67.pdf");

        // 前端传参的路径
        String paramPath = "d://test/usr/xj-data\\class_style\\1\\01e13420-6a0a-45c4-9ee6-64cecbc30b67.pdf";
        String standardParam = PathNormalizer.normalize(paramPath);

        // 遍历集合匹配标准化后的路径
        boolean contains = pathList.stream()
                .map(PathNormalizer::normalize)
                .anyMatch(standardParam::equals);

    }
}
