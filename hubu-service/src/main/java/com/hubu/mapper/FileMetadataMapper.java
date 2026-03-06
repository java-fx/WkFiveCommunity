package com.hubu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hubu.entity.FileMetadata;
import org.apache.ibatis.annotations.Param;

public interface FileMetadataMapper extends BaseMapper<FileMetadata> {
    FileMetadata selectByMd5(@Param("md5") String md5);
    int updateUploadStatus(@Param("fileId") Long fileId, @Param("status") Integer status);
}