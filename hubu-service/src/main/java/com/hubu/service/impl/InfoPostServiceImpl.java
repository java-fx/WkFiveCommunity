package com.hubu.service.impl;

import com.hubu.dto.InfoPostDTO;
import com.hubu.dto.InfoPostDetailDTO;
import com.hubu.entity.InfoPost;
import com.hubu.mapper.InfoPostMapper;
import com.hubu.service.InfoPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InfoPostServiceImpl implements InfoPostService {

    @Autowired
    private  InfoPostMapper infoPostMapper;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");


    // 新增：给后台管理使用，查询全部
    public List<InfoPost> listAllAdmin() {
        return infoPostMapper.selectAllAdmin();
    }

    @Override
    public List<InfoPostDTO> list(String type) {
        List<InfoPost> list = infoPostMapper.selectPublished(type);

        List<InfoPostDTO> res = new ArrayList<>();
        for (InfoPost p : list) {
            InfoPostDTO dto = new InfoPostDTO();
            dto.setId(buildFrontId(p));
            dto.setType(p.getType());
            dto.setTitle(p.getTitle());
            dto.setSummary(p.getSummary());
            dto.setAuthor(p.getAuthor());
            dto.setPriority(p.getPriority());
            dto.setSticky(Boolean.TRUE.equals(p.getSticky()));

            dto.setCoverUrl(p.getCoverUrl());  // 封面
            dto.setLinkUrl(p.getLinkUrl());    // 跳转链接
            dto.setDate(p.getPublishDate() == null ? null : p.getPublishDate().format(FMT));

            res.add(dto);
        }
        return res;
    }

    @Override
    public InfoPostDetailDTO getById(Long id) {
        InfoPost post = infoPostMapper.selectById(id);
        InfoPostDetailDTO dto = new InfoPostDetailDTO();
        if (post != null) {
            dto.setId(post.getId());
            dto.setType(post.getType());
            dto.setTitle(post.getTitle());
            dto.setSummary(post.getSummary());
            dto.setContent(post.getContent());  // 富文本
            dto.setAuthor(post.getAuthor());
            dto.setCoverUrl(post.getCoverUrl());
            dto.setLinkUrl(post.getLinkUrl());
            dto.setPublishDate(post.getPublishDate() == null ? null : post.getPublishDate().format(FMT));
            dto.setExpireDate(post.getExpireDate() == null ? null : post.getExpireDate().format(FMT));
            dto.setPriority(post.getPriority());
            dto.setSticky(post.getSticky());
            dto.setStatus(post.getStatus());
        }
        return dto;
    }

    @Transactional
    @Override
    public Long create(InfoPostDetailDTO dto) {
        InfoPost post = new InfoPost();
        post.setType(dto.getType());
        post.setTitle(dto.getTitle());
        post.setSummary(dto.getSummary());
        post.setContent(dto.getContent());  // 设置富文本
        post.setAuthor(dto.getAuthor());
        post.setCoverUrl(dto.getCoverUrl());
        post.setLinkUrl(dto.getLinkUrl());
        post.setPublishDate(dto.getPublishDate() != null ? LocalDate.parse(dto.getPublishDate()) : null);
        post.setExpireDate(dto.getExpireDate() != null ? LocalDate.parse(dto.getExpireDate()) : null);
        post.setPriority(dto.getPriority());
        post.setSticky(dto.getSticky());
        post.setStatus(dto.getStatus());

        infoPostMapper.insert(post);
        return post.getId();
    }

    @Transactional
    @Override
    public void update(InfoPostDetailDTO dto) {
        InfoPost post = new InfoPost();
        post.setId(dto.getId());
        post.setType(dto.getType());
        post.setTitle(dto.getTitle());
        post.setSummary(dto.getSummary());
        post.setContent(dto.getContent());  // 更新富文本
        post.setAuthor(dto.getAuthor());
        post.setCoverUrl(dto.getCoverUrl());
        post.setLinkUrl(dto.getLinkUrl());
        post.setPublishDate(dto.getPublishDate() != null ? LocalDate.parse(dto.getPublishDate()) : null);
        post.setExpireDate(dto.getExpireDate() != null ? LocalDate.parse(dto.getExpireDate()) : null);
        post.setPriority(dto.getPriority());
        post.setSticky(dto.getSticky());
        post.setStatus(dto.getStatus());

        infoPostMapper.update(post);
    }

    @Transactional
    @Override
    public void updateStatus(Long id, Integer status) {
        infoPostMapper.updateStatus(id, status);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        infoPostMapper.deleteById(id);
    }

    private String buildFrontId(InfoPost p) {
        String prefix = switch (p.getType()) {
            case "notice" -> "n";
            case "veteran" -> "v";
            case "art" -> "a";
            case "moments" -> "m";
            default -> "x";
        };
        return prefix + p.getId();
    }
}