package com.hubu.service;

import com.hubu.dto.InfoPostDTO;
import com.hubu.dto.InfoPostDetailDTO;
import com.hubu.entity.InfoPost;

import java.util.List;

public interface InfoPostService {

    // 获取所有发布的文章
    List<InfoPostDTO> list(String type);


    List<InfoPost> listAllAdmin();

    // 获取文章详情
    InfoPostDetailDTO getById(Long id);

    // 创建新文章
    Long create(InfoPostDetailDTO dto);

    // 更新文章
    void update(InfoPostDetailDTO dto);



    // 更新文章状态（上下线）
    void updateStatus(Long id, Integer status);

    // 删除文章
    void delete(Long id);
}
