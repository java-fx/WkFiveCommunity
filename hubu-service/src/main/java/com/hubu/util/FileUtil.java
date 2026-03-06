package com.hubu.util;

import com.google.common.base.Strings;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.regex.Pattern;

public class FileUtil {



    /**
     * 将图片文件转换为Base64字符串（前端可直接用<img src="data:image/jpeg;base64,..."/>展示）
     * @param imageFile 本地图片文件
     * @return Base64编码字符串（包含data协议头）
     * @throws IOException 读写异常
     */
    public static String convertImageToBase64(File imageFile) throws IOException {
        if (imageFile == null || !imageFile.exists() || !imageFile.isFile()) {
            throw new FileNotFoundException("图片文件不存在或不是有效文件: " + (imageFile != null ? imageFile.getAbsolutePath() : "null"));
        }

        // 读取文件字节
        byte[] imageBytes = Files.readAllBytes(Paths.get(imageFile.getAbsolutePath()));

        // 生成Base64编码（带协议头）
        String contentType = getContentType(imageFile.getName());
        return "data:" + contentType + ";base64," + Base64.getEncoder().encodeToString(imageBytes);
    }
    /**
     * 根据文件名获取MIME类型
     * @param fileName 文件名（含后缀）
     * @return MIME类型（默认image/jpeg）
     */
    private static String getContentType(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return MediaType.IMAGE_JPEG_VALUE;
        }

        String suffix = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return switch (suffix) {
            case "png" -> MediaType.IMAGE_PNG_VALUE;
            case "gif" -> MediaType.IMAGE_GIF_VALUE;
            case "bmp" -> "image/bmp";
            case "webp" -> "image/webp";
            default -> // jpg/jpeg等默认用jpeg
                    MediaType.IMAGE_JPEG_VALUE;
        };
    }

    /**
     * 根据原文件名和对象ID 生成文件名
     * @param id 存储文件ID
     * @param originFile 原文件
     * @return 生成文件名
     */
    public static String generateFileName( MultipartFile originFile,String id){
        // 3. 生成唯一文件名（避免冲突）
        String originalFilename = originFile.getOriginalFilename();
        String suffix = null;
        if (originalFilename != null) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return id + suffix;
    }


    /**
     * 提取文件路径的文件类型（带点，例如.pdf、.docx）
     * 支持路径分隔符：/、\（混合分隔符也兼容）
     * 支持任意层级路径，处理null、空字符串、首尾空格等边界情况
     *
     * @param filePath 文件路径（如/class_report/1.pdf、\class_report\2\3/4/1.pdf）
     * @return 带点的文件类型（如.pdf），无有效扩展名返回空字符串
     */
    public static String getFileType(String filePath) {
        // 1. 空值/全空格处理
        if (filePath == null || filePath.trim().isEmpty()) {
            return "";
        }

        // 2. 去除首尾空格，统一处理路径
        String cleanPath = filePath.trim();

        // 3. 找到最后一个点的位置（核心：扩展名的起始标识）
        int lastDotIndex = cleanPath.lastIndexOf('.');
        if (lastDotIndex == -1) {
            // 路径中无点，无扩展名
            return "";
        }

        // 4. 找到最后一个路径分隔符（/ 或 \）的位置
        int lastSeparatorIndex = Math.max(
                cleanPath.lastIndexOf('/'),
                cleanPath.lastIndexOf('\\')
        );

        // 5. 校验：点必须在最后一个分隔符之后，且点不是路径的最后一个字符
        // 排除场景：/class_report/1.（点在末尾）、/class_report/folder.1/2（点在路径中）
        if (lastDotIndex > lastSeparatorIndex && lastDotIndex < cleanPath.length() - 1) {
            return cleanPath.substring(lastDotIndex); // 返回带点的扩展名
        }

        // 无有效扩展名
        return "";
    }




    // 匹配IE/Edge浏览器的User-Agent正则
    private static final Pattern IE_EDGE_PATTERN = Pattern.compile("MSIE|Trident|Edge", Pattern.CASE_INSENSITIVE);

    /**
     * 编码下载文件名，兼容所有浏览器
     * @param originalFileName 原始中文文件名（如：测试文件.pdf）
     * @return 编码后的Content-Disposition值
     */
    public static String encodeDownloadFileName(String originalFileName) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String userAgent = request.getHeader("User-Agent");
        String encodedFileName;

        try {
            if (userAgent != null && IE_EDGE_PATTERN.matcher(userAgent).find()) {
                // IE/Edge浏览器：使用URLEncoder编码（需替换+为%20，因为URLEncoder会把空格转+）
                encodedFileName = URLEncoder.encode(originalFileName, StandardCharsets.UTF_8.name())
                        .replaceAll("\\+", "%20");
                return String.format("attachment; filename=\"%s\"", encodedFileName);
            } else {
                // Chrome/Firefox/Safari：使用RFC 5987标准（filename*=UTF-8''编码后的文件名）
                String rfcFileName = URLEncoder.encode(originalFileName, StandardCharsets.UTF_8.name())
                        .replaceAll("\\+", "%20");
                // 同时保留filename（兼容兜底），filename*（主流浏览器优先解析）
                return String.format("attachment; filename=\"%s\"; filename*=UTF-8''%s",
                        new String(originalFileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1),
                        rfcFileName);
            }
        } catch (Exception e) {
            // 异常兜底：直接使用ISO_8859_1编码
            try {
                return "attachment; filename=\"" + new String(originalFileName.getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1) + "\"";
            } catch (Exception ex) {
                return "attachment; filename=\"download.file\"";
            }
        }
    }
}
