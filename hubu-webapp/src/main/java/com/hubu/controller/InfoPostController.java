package com.hubu.controller;

import com.hubu.dto.InfoPostDTO;
import com.hubu.service.InfoPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/screen")
@RequiredArgsConstructor
@CrossOrigin // 前后端分离时解决跨域
public class InfoPostController {

    @Autowired
    private final InfoPostService infoPostService;

    @GetMapping("/posts")
    public List<InfoPostDTO> list(@RequestParam(required = false, defaultValue = "all") String type) {
        return infoPostService.list(type);
    }
}
