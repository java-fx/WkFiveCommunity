package com.hubu.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 定义系统字典类,构建系统各常量的层级关系
 * </p>
 *
 * @author fengx
 * @since 2019-02-25
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("core_dict")
public class Dictionary implements  Comparable<Dictionary> {


    /**
     * root节点 字符串
     */
    private final static String rootNode = "root";

    /**
     * 字典ID
     */
    @TableId
    private String did;

    /**
     * 字典硬编码
     */
    private String hardCode;

    /**
     * 字典类型
     */
    private String type;

    /**
     * 字典父ID
     */
    private String pId;

    /**
     * 字典名称
     */
    private String name;

    /**
     * 字典值
     */
    private String value;

    /**
     * 字典主题
     */
    private String subject;

    /**
     * 字典摘要
     */
    private String summary;

    /**
     * 字典的URL
     */
    private String url;

    /**
     * 是否可用
     */
    private boolean active;

    /**
     * 最后更新时间
     */
    private Long lastUpdate;

    /**
     * 排序ID
     */
    private int seqId;

    /**
     * 字典状态
     */
    private Integer status;


    /**
     * 字典的子节点集合
     */
    @TableField(exist = false)
    @JSONField(serialize = false)
    private transient final List<Dictionary> children = new ArrayList<>();

    /**
     * 判断该节点是否为root节点
     *
     * @return 是则返回true
     */
    @java.beans.Transient
    public boolean isRoot() {
        return this.pId == null || this.pId.isEmpty() || rootNode.equalsIgnoreCase(pId);
    }

    /**
     * 获取字典的子节点
     *
     * @return 子节点集合
     */
    @java.beans.Transient
    public List<Dictionary> getChildren() {
        return children;
    }

    public void addChild(Dictionary dict) {
        if (dict != null) {
            this.children.add(dict);
        }
    }


    @Override
    public int compareTo(Dictionary o) {
        return this.getSeqId() - o.getSeqId();
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }

}
