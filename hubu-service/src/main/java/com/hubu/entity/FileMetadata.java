// FileMetadata.java
package com.hubu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("file_metadata")
public class FileMetadata {
    @TableId(type = IdType.AUTO)
    private Long fileId;

    private String fileName;

    private Long fileSize;

    private String fileType;

    private String fileExt;

    private String storagePath;

    private String md5;

    private Long uploaderId;

    private Long personalId;

    @TableField("upload_status")
    private Integer uploadStatus; // 0-未完成 1-完成

    private Integer totalChunks;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}