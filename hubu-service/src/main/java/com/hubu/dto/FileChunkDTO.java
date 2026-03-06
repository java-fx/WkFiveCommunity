// FileChunkDTO.java - 分片上传DTO
package com.hubu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class FileChunkDTO {
    @NotBlank(message = "文件MD5不能为空")
    private String md5;

    private String fileName;

    private String fileExt;

    @NotNull(message = "分片索引不能为空")
    private Integer chunkIndex; // 分片索引(从0开始)

    @NotNull(message = "总分片数不能为空")
    private Integer totalChunks;

    @NotNull(message = "分片文件不能为空")
    private MultipartFile chunkFile;

    private long fileSize;

    private Long personalId; // 可选,关联学生ID
}
