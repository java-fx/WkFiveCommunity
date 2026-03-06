// FileStorageService.java
package com.hubu.service;

import com.hubu.dto.FileChunkDTO;
import com.hubu.dto.FileInfoDTO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface FileStorageService {
    /**
     * 初始化分片上传
     */
    FileInfoDTO initMultipartUpload(FileChunkDTO dto, Long uploaderId);

    /**
     * 上传分片
     */
    boolean uploadChunk(FileChunkDTO dto);

    /**
     * 合并分片
     */
    FileInfoDTO completeMultipartUpload(String md5);

    /**
     * 检查分片是否已上传
     */
    List<Integer> checkUploadedChunks(String md5);

    /**
     * 下载文件
     */
    void downloadFile(Long fileId, HttpServletResponse response);

    /**
     * 删除文件
     */
    boolean deleteFile(Long fileId, Long operatorId);

    /**
     * 根据学生ID查询文件
     */
    List<FileInfoDTO> getFilesByPersonalId(Long personalId);


    /**
     * 上传文件并返回访问URL
     * @param file 文件
     * @return 照片访问URL
     */
    String uploadFile(MultipartFile file, String saveFileName, String relativePath );



    List<String> uploadFiles(MultipartFile[] files,String relativePath);

      boolean  deleteFile(String relativePath);

}