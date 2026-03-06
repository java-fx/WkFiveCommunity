package com.hubu.dto;


import lombok.Data;

@Data
public class InfoPostDTO {
    private String id;
    private String type;
    private String title;
    private String summary;
    private String date;
    private String author;

    private String coverUrl;
    private String linkUrl;

    private Integer priority;
    private Boolean sticky;
}

