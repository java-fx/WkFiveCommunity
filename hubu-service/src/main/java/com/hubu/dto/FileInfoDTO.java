
// FileInfoDTO.java - 文件信息DTO
package com.hubu.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FileInfoDTO {
    private Long fileId;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String fileExt;
    private String md5;
    private Long uploaderId;
    private Long personalId;
    private Integer uploadStatus;
    private LocalDateTime createTime;
}