package com.hubu.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装类
 * 用于统一封装分页查询的结果，包含总记录数和当前页数据列表
 * @param <T> 数据列表的元素类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {
    /**
     * 总记录数
     */
    private long total;

    /**
     * 当前页的数据列表
     */
    private List<T> list;

    /**
     * 快速创建分页结果对象的静态方法
     * @param total 总记录数
     * @param list 当前页数据列表
     * @param <T> 数据类型
     * @return 分页结果对象
     */
    public static <T> PageResult<T> of(long total, List<T> list) {
        return new PageResult<>(total, list);
    }
}
