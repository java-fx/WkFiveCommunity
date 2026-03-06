// FileController.java
package com.hubu.controller;

import com.hubu.dto.FileChunkDTO;
import com.hubu.model.DSResponse;
import com.hubu.service.FileStorageService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/files")
@Slf4j
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 初始化分片上传
     */
    //@PostMapping("/multipart/init")
    @PostMapping("/multipart/init")
    public DSResponse initMultipartUpload(
             @RequestBody FileChunkDTO dto) {

        // 添加参数验证日志
        log.info("初始化分片上传 - uploaderId: {}, fileName: {}", dto.getFileName());

        try {
//            // 验证上传者ID有效性（如果需要）
//            if (uploaderId <= 0) {
//                return DSResponse.failure("无效的上传者ID");
//            }

            DSResponse dsResponse = new DSResponse();
            dsResponse.setData(fileStorageService.initMultipartUpload(dto, 1L));
            return dsResponse;
        } catch (Exception e) {
            log.error("初始化分片上传失败", e);
            return DSResponse.failure(e.getMessage());
        }
    }



    /**
     * 上传分片
     */
    @PostMapping("/multipart/chunk")
    public DSResponse uploadChunk(@Valid FileChunkDTO dto) {
        DSResponse dsResponse = new DSResponse();
        try {
            dsResponse.setData(fileStorageService.uploadChunk(dto));
        } catch (Exception e) {
            return DSResponse.failure(e.getMessage());
        }
        return dsResponse;
    }

    /**
     * 完成分片上传
     */
    @PostMapping("/multipart/complete")
    public DSResponse completeMultipartUpload(@RequestParam String md5) {
        DSResponse dsResponse = new DSResponse();
        try {
            dsResponse.setData(fileStorageService.completeMultipartUpload(md5));
        } catch (Exception e) {
            return DSResponse.failure(e.getMessage());
        }
        return dsResponse;
    }

    /**
     * 检查已上传分片
     */
    @GetMapping("/multipart/check")
    public DSResponse checkUploadedChunks(@RequestParam String md5) {
        DSResponse dsResponse = new DSResponse();
        dsResponse.setData(fileStorageService.checkUploadedChunks(md5));
        return dsResponse;
    }

    /**
     * 下载文件
     */
    @GetMapping("/download/{fileId}")
    public void downloadFile(@PathVariable Long fileId, HttpServletResponse response) {
        fileStorageService.downloadFile(fileId, response);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{fileId}")
    public DSResponse deleteFile(@PathVariable Long fileId,
                                          @RequestHeader("X-Operator-Id") Long operatorId) {
        DSResponse dsResponse = new DSResponse();
        try {
            dsResponse.setData(fileStorageService.deleteFile(fileId, operatorId));
        } catch (Exception e) {
            return DSResponse.failure(e.getMessage());
        }
        return dsResponse;
    }

    /**
     * 获取学生关联文件
     */
    @GetMapping("/personal/{personalId}")
    public DSResponse getFilesByPersonalId(@PathVariable Long personalId) {
        DSResponse dsResponse = new DSResponse();
        dsResponse.setData(fileStorageService.getFilesByPersonalId(personalId));
        return  dsResponse;
    }
}