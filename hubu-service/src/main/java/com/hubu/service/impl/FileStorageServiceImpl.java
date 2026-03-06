// FileStorageServiceImpl.java
package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.base.Strings;
import com.hubu.dto.FileChunkDTO;
import com.hubu.dto.FileInfoDTO;
import com.hubu.entity.FileMetadata;
import com.hubu.entity.User;
import com.hubu.mapper.FileMetadataMapper;
import com.hubu.service.FileStorageService;
import com.hubu.service.UserService;
import com.hubu.util.BeanCopyUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {


    @Value("${file.storage.base-path}")
    private String baseStoragePath;

    @Value("${file.temp.chunk-path}")
    private String tempChunkPath;

    @Autowired
    private FileMetadataMapper fileMetadataMapper;

    @Autowired
    private UserService userService;

    // 初始化存储目录
   // @Override
    public void afterPropertiesSet() throws Exception {
        Path basePath = Paths.get(baseStoragePath);
        Path chunkPath = Paths.get(tempChunkPath);
        if (!Files.exists(basePath)) {
            Files.createDirectories(basePath);
        }
        if (!Files.exists(chunkPath)) {
            Files.createDirectories(chunkPath);
        }
    }

    @Override
    public FileInfoDTO initMultipartUpload(FileChunkDTO dto, Long uploaderId) {
        // 验证上传者
        User uploader = userService.getById(uploaderId.intValue());
        if (uploader == null) {
            throw new IllegalArgumentException("上传者不存在");
        }

        // 检查文件是否已存在
        FileMetadata existingFile = fileMetadataMapper.selectByMd5(dto.getMd5());
        if (existingFile != null && existingFile.getUploadStatus() == 1) {
            return BeanCopyUtils.copy(existingFile, FileInfoDTO.class);
        }

        // 创建文件元信息
        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setFileName(dto.getFileName());
        fileMetadata.setFileExt(dto.getFileExt());
        fileMetadata.setMd5(dto.getMd5());
        fileMetadata.setUploaderId(uploaderId);
        fileMetadata.setPersonalId(dto.getPersonalId());
        fileMetadata.setTotalChunks(dto.getTotalChunks());
        fileMetadata.setUploadStatus(0); // 未完成

        fileMetadata.setFileSize(dto.getFileSize());
        fileMetadata.setStoragePath("");

        // 计算文件大小
        if (existingFile == null) {
            fileMetadataMapper.insert(fileMetadata);
            return BeanCopyUtils.copy(fileMetadata, FileInfoDTO.class);
        } else {
            existingFile.setTotalChunks(dto.getTotalChunks());
            fileMetadataMapper.updateById(existingFile);
            return BeanCopyUtils.copy(existingFile, FileInfoDTO.class);
        }
    }



    @Override
    @Transactional
    public boolean uploadChunk(FileChunkDTO dto) {

        String md5 = dto.getMd5();


        try {
            // 创建临时分片目录
            String chunkDir = tempChunkPath + File.separator + dto.getMd5();

            Path chunkDirPath = Paths.get(chunkDir);
            if (!Files.exists(chunkDirPath)) {
                Files.createDirectories(chunkDirPath);
            }

            // 写入分片文件
            String chunkFileName = dto.getChunkIndex().toString();
            Path chunkFilePath = chunkDirPath.resolve(chunkFileName);
            InputStream in = dto.getChunkFile().getInputStream();
            OutputStream out = Files.newOutputStream(chunkFilePath);
            FileCopyUtils.copy(in, out);

            // 验证分片MD5
            String chunkMd5 = DigestUtils.md5DigestAsHex(Files.newInputStream(chunkFilePath));
            if (!chunkMd5.equals(DigestUtils.md5DigestAsHex(dto.getChunkFile().getInputStream()))) {
                Files.delete(chunkFilePath);
                throw new IOException("分片MD5校验失败");
            }

            return true;
        } catch (Exception e) {
            log.error("分片上传失败", e);
            return false;
        }
    }
    @Override
    @Transactional
    public FileInfoDTO completeMultipartUpload(String md5) {
        FileMetadata fileMetadata = fileMetadataMapper.selectByMd5(md5);
        if (fileMetadata == null) {
            throw new IllegalArgumentException("文件不存在");
        }

        try {
            // 合并分片
            String chunkDir = tempChunkPath + File.separator + md5;
            Path chunkDirPath = Paths.get(chunkDir);
            if (!Files.exists(chunkDirPath)) {
                throw new IOException("分片目录不存在");
            }

            // 创建最终文件路径
            String fileExt = fileMetadata.getFileExt() != null ? "." + fileMetadata.getFileExt() : "";
            String storageFileName = md5 + fileExt;
            Path storagePath = Paths.get(baseStoragePath, storageFileName);

            // 检查目标文件父目录是否存在，不存在则创建
            if (!Files.exists(storagePath.getParent())) {
                Files.createDirectories(storagePath.getParent());
            }

            // 合并所有分片（核心修复：使用缓冲流+分段读写）
            try (BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(storagePath), 8192)) {
                for (int i = 0; i < fileMetadata.getTotalChunks(); i++) {
                    Path chunkPath = chunkDirPath.resolve(String.valueOf(i));

                    // 增强校验：检查分片是否存在且可读
                    if (!Files.exists(chunkPath)) {
                        throw new IOException("分片" + i + "不存在");
                    }
                    if (!Files.isReadable(chunkPath)) {
                        throw new IOException("分片" + i + "不可读");
                    }

                    // 每个分片使用缓冲流读取，避免大文件一次读取
                    try (BufferedInputStream in = new BufferedInputStream(Files.newInputStream(chunkPath), 8192)) {
                        byte[] buffer = new byte[8192];
                        int bytesRead;
                        // 分段读写，确保每次数据都被正确写入
                        while ((bytesRead = in.read(buffer)) != -1) {
                            out.write(buffer, 0, bytesRead);
                        }
                        out.flush(); // 每个分片写完强制刷新，避免数据积压
                    } catch (IOException e) {
                        throw new IOException("处理分片" + i + "失败: " + e.getMessage(), e);
                    }
                }
            }

            // 验证完整文件MD5（使用缓冲流提升大文件处理性能）
            try (BufferedInputStream in = new BufferedInputStream(Files.newInputStream(storagePath))) {
                String fileMd5 = DigestUtils.md5DigestAsHex(in);
                if (!fileMd5.equals(md5)) {
                    Files.delete(storagePath);
                    throw new IOException("文件合并后MD5校验失败");
                }
            }

            // 更新文件元信息
            fileMetadata.setStoragePath(storageFileName);
            fileMetadata.setFileSize(Files.size(storagePath));
            fileMetadata.setUploadStatus(1); // 完成上传
            fileMetadataMapper.updateById(fileMetadata);

            // 删除临时分片目录（延迟到最后，避免合并中断时分片丢失）
            deleteDirectory(chunkDirPath.toFile());

            return BeanCopyUtils.copy(fileMetadata, FileInfoDTO.class);
        } catch (Exception e) {
            // 异常时清理不完整文件
            try {
                String fileExt = fileMetadata.getFileExt() != null ? "." + fileMetadata.getFileExt() : "";
                Path storagePath = Paths.get(baseStoragePath, md5 + fileExt);
                Files.deleteIfExists(storagePath);
            } catch (IOException ex) {
                log.error("清理异常文件失败", ex);
            }
            log.error("合并分片失败", e);
            throw new RuntimeException("文件上传失败");
        }
    }

    @Override
    public List<Integer> checkUploadedChunks(String md5) {
        List<Integer> uploadedChunks = new ArrayList<>();
        String chunkDir = tempChunkPath + File.separator + md5;
        File dir = new File(chunkDir);

        if (dir.exists() && dir.isDirectory()) {
            File[] chunkFiles = dir.listFiles();
            if (chunkFiles != null) {
                for (File file : chunkFiles) {
                    try {
                        uploadedChunks.add(Integer.parseInt(file.getName()));
                    } catch (NumberFormatException e) {
                        log.warn("无效的分片文件名: {}", file.getName());
                    }
                }
            }
        }
        return uploadedChunks;
    }

    @Override
    public void downloadFile(Long fileId, HttpServletResponse response) {
        FileMetadata fileMetadata = fileMetadataMapper.selectById(fileId);
        if (fileMetadata == null || fileMetadata.getUploadStatus() != 1) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path filePath = Paths.get(baseStoragePath, fileMetadata.getStoragePath());
        if (!Files.exists(filePath)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            response.setContentType(fileMetadata.getFileType() != null ?
                    fileMetadata.getFileType() : "application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + new String(fileMetadata.getFileName().getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1) + "\"");
            response.setContentLengthLong(fileMetadata.getFileSize());

            try (InputStream in = Files.newInputStream(filePath);
                 OutputStream out = response.getOutputStream()) {
                FileCopyUtils.copy(in, out);
            }
        } catch (Exception e) {
            log.error("文件下载失败", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public boolean deleteFile(Long fileId, Long operatorId) {
        // 验证操作者权限(简化版)
        User operator = userService.getById(operatorId.intValue());
        if (operator == null) {
            throw new IllegalArgumentException("操作者不存在");
        }

        FileMetadata fileMetadata = fileMetadataMapper.selectById(fileId);
        if (fileMetadata == null) {
            return false;
        }

        // 删除物理文件
        try {
            Path filePath = Paths.get(baseStoragePath, fileMetadata.getStoragePath());
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
        } catch (Exception e) {
            log.error("删除物理文件失败", e);
            throw new RuntimeException("文件删除失败");
        }

        // 删除数据库记录
        return fileMetadataMapper.deleteById(fileId) > 0;
    }

    @Override
    public List<FileInfoDTO> getFilesByPersonalId(Long personalId) {
        QueryWrapper<FileMetadata> query = new QueryWrapper<>();
        query.eq("personal_id", personalId)
                .eq("upload_status", 1)
                .orderByDesc("create_time");

        return fileMetadataMapper.selectList(query).stream()
                .map(file -> BeanCopyUtils.copy(file, FileInfoDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public String uploadFile(MultipartFile file, String saveFileName, String relativePath) {


        // 1. 验证文件合法性
        validateFile(file);

        // 3. 生成唯一文件名（避免冲突）
        if(Strings.isNullOrEmpty(saveFileName)){
            String originalFilename = file.getOriginalFilename();
            String suffix = null;
            if (originalFilename != null) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            saveFileName = UUID.randomUUID().toString().replaceAll("-", "") + suffix;
        }

        // 4. 构建存储路径（按学生编号分类，与项目现有存储逻辑一致）
        String dirPath = baseStoragePath + relativePath ;

        File dir = new File(dirPath);

        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("创建存储目录失败：" + dirPath);
        }

        // 保存文件
        File destFile = new File(dirPath + File.separator+ saveFileName);

        try {
            file.transferTo(destFile);
            log.info("文件上传成功：{}", destFile.getAbsolutePath());
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件保存失败：" + e.getMessage());
        }

        // 6. 返回访问URL（与项目静态资源映射配置匹配）
        // FIXME todo只返回相对路径XXXX
       // return dirPath + File.separator + saveFileName;
        return relativePath + File.separator + saveFileName;
    }


    /**
     * 多文件上传处理方法
     * @param files 待上传的文件数组
     * @return 文件访问URL列表
     * @throws IOException 当任一文件处理失败时抛出
     */
    public List<String> uploadFiles(MultipartFile[] files,String relativePath)   {
        if (files == null || files.length == 0) {
            return new ArrayList<>();
        }

        List<String> fileUrls = new ArrayList<>(files.length);
        for (MultipartFile file : files) {
            // 单个文件上传失败会中断整个批量上传（根据业务可调整为部分成功）fixme todo
            String fileUrl = uploadFile(file,"fileNAme",relativePath);
            fileUrls.add(fileUrl);
        }
        return fileUrls;
    }

    /**
     * 验证文件合法性（大小、类型等）
     */
    private void validateFile(MultipartFile file) {
        // 验证文件是否为空
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        // 验证文件大小（限制100MB，可根据业务调整）
        long maxSize = 100 * 1024 * 1024; // 100MB
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小不能超过100MB");
        }

        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        String fileExt = getFileExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(fileExt.toLowerCase())) {
            throw new IllegalArgumentException("不支持的文件类型：" + fileExt);
        }
    }


    public  boolean  deleteFile(String relativePath){

        // 4. 构建存储路径（按学生编号分类，与项目现有存储逻辑一致）
        String dirPath = baseStoragePath + relativePath ;
        if (Strings.isNullOrEmpty(dirPath)) {
            return false;
        }
        File file = new File(dirPath);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }



    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }





    // 允许上传的文件类型（根据实际业务扩展）
    private static final List<String> ALLOWED_EXTENSIONS = List.of(
            "jpg", "jpeg", "png", "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt"
    );

    // 工具方法:删除目录
    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        if(dir.delete()){
            log.info("文件:{}删除成功",dir.getName());
        }else {
            log.info("文件:{}删除失败",dir.getName());
        }
    }



}