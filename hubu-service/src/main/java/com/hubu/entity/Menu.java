package com.hubu.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hubu.base.AbstractTreeEntity;
import lombok.Data;

import java.io.Serial;
import java.util.Objects;

/**
 * <p>
 * 菜单
 * </p>
 *
 * @author fengx
 * @since 2019-01-23
 */
@TableName("sys_menu")
@Data
public class Menu extends AbstractTreeEntity<Menu> implements Comparable<Menu> {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 菜单名称
     */
    @TableField(value = "menu_name")
    private String menuName;

    /**
     * 菜单值
     */
    @TableField(value = "menu_value")
    private String menuValue;

    /**
     * source
     */
    private String source;

    /**
     * 菜单图标
     */
    private String icon;

    /**
     * 链接地址
     */
    @TableField()
    private String url;

    /**
     * 打开方式
     */
    private String target;

    /**
     * 是否显示
     */
    @TableField(value = "is_show")
    private boolean shows;

    @TableField(value = "is_active")
    private boolean active;

    @TableField("bg_color")
    private String bgColor;

    /**
     * 权限标识
     */
    private String permission;

    @TableField(exist = false)
    private Integer dataCount;

    @TableField("create_by")
    private Integer createId;


    @TableField("update_by")
    private Integer updateId;



    public void addChild(Menu menu) {
        if (null != menu) {
            this.children.add(menu);
        }
    }

    public Menu() {

    }

    public Menu(String menuName, String url) {
        this.menuName = menuName;
        this.url = url;
    }

    public Menu(String menuName, Integer parentId, Integer sort) {
        this.menuName = menuName;
        this.parentId = parentId;
        this.sort = sort;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }

        Menu menu = (Menu) o;

        return shows == menu.shows
                && active == menu.active
                && (Objects.equals(menuName, menu.menuName))
                && (Objects.equals(id, menu.id))
                && (Objects.equals(menuValue, menu.menuValue))
                && (Objects.equals(updateId, menu.updateId));
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (id != null ? id.hashCode() : 0);
        return result;
    }

    public String toString() {
        return JSON.toJSONString(this,
                JSONWriter.Feature.WriteNulls,          // 对应 WriteMapNullValue（输出Map的空值）
                JSONWriter.Feature.WriteNullStringAsEmpty  // 对应 WriteNullStringAsEmpty（空字符串输出为""）
        );
    }

    @Override
    public int compareTo(Menu o) {
        return Integer.compare(this.getSort() - o.getSort(), 0);
    }
}
