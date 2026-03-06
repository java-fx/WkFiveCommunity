package com.hubu.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin/upload")
@RequiredArgsConstructor
public class UploadController {

  //  @Value("${upload.dir}")
    private static final String uploadDir = "D://test";

    @PostMapping("/cover")
    public Map<String, String> uploadCover(@RequestParam("file") MultipartFile file) throws IOException {

        String ext = Optional.ofNullable(file.getOriginalFilename())
                .filter(n -> n.contains("."))
                .map(n -> n.substring(n.lastIndexOf(".")))
                .orElse(".jpg");

        String filename = "cover_" + System.currentTimeMillis() + ext;

        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        File target = new File(dir, filename);
        file.transferTo(target);

        // 返回可访问URL
        String url = "/" + filename;

        return Map.of("url", url);
    }
}

