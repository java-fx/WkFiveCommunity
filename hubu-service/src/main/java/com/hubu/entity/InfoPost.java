package com.hubu.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class InfoPost {
    private Long id;
    private String type;        // notice/veteran/art/moments
    private String title;
    private String summary;
    private String author;
    private String coverUrl;
    private LocalDate publishDate;
    private LocalDate expireDate;
    private String content;   // 新增
    private String linkUrl;   // 新增
    private Integer priority;
    private Boolean sticky;
    private Integer status;
}
