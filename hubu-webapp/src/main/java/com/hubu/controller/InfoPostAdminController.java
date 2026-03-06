package com.hubu.controller;

import com.hubu.dto.InfoPostDTO;
import com.hubu.dto.InfoPostDetailDTO;
import com.hubu.entity.InfoPost;
import com.hubu.service.InfoPostService;
import com.hubu.vo.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/posts")
public class InfoPostAdminController {

    @Autowired
    private final InfoPostService infoPostService;

    public InfoPostAdminController(InfoPostService infoPostService) {
        this.infoPostService = infoPostService;
    }

    // 获取文章列表
    @GetMapping("/get-all")
    public List<InfoPost> getAll() {
        return infoPostService.listAllAdmin();
    }

    // 获取文章列表
    @GetMapping
    public List<InfoPostDTO> getPosts(@RequestParam(required = false) String type) {
        return infoPostService.list(type != null ? type : "all");
    }

    // 获取文章详情
    @GetMapping("/{id}")
    public InfoPostDetailDTO getPostById(@PathVariable Long id) {
        return infoPostService.getById(id);
    }

    // 创建文章
    @PostMapping
    public Long createPost(@RequestBody InfoPostDetailDTO dto) {
        return infoPostService.create(dto);
    }

    // 更新文章
    @PutMapping("/{id}")
    public void updatePost(@PathVariable Long id, @RequestBody InfoPostDetailDTO dto) {
        dto.setId(id);
        dto.setPublishDate("2026-02-28");
        infoPostService.update(dto);
    }

    // 删除文章
    @DeleteMapping("/{id}")
    public void deletePost(@PathVariable Long id) {
        infoPostService.delete(id);
    }

    // 更新文章状态（上下线）
    @PatchMapping("/{id}/status")
    public void updatePostStatus(@PathVariable Long id, @RequestParam Integer status) {
        infoPostService.updateStatus(id, status);
    }

}

