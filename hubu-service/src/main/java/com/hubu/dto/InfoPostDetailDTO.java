package com.hubu.dto;

import lombok.Data;

@Data
public class InfoPostDetailDTO {
    private Long id;
    private String type;
    private String title;
    private String summary;
    private String content;

    private String author;
    private String coverUrl;
    private String linkUrl;

    private String publishDate;
    private String expireDate;

    private Integer priority;
    private Boolean sticky;
    private Integer status;
}

