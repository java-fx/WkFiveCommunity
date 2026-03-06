package com.hubu.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 大屏返回数据封装
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ScreenDataBean {
    private String name;
    private Integer value;
    private String code;
    private   Double growth;
    private Integer level;

    private String cnName;

    public ScreenDataBean(String name, Integer value) {
        this.name = name;
        this.value = value;
    }
    public ScreenDataBean(String name, Integer value, String code) {
        this.name = name;
        this.value = value;
        this.code = code;
    }

    public ScreenDataBean(String name, Integer value, Double growth) {
        this.name = name;
        this.value = value;
        this.growth = growth;
    }
}
