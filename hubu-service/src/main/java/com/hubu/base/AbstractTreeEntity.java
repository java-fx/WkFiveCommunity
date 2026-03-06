package com.hubu.base;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.List;

/**
 * <p>
 * 抽象数据实体,主要定义了父节点,节点level,排序等树形结构的共同属性字段
 * </p>
 *
 * @author : fengx
 * @version 1.0
 * @since : 2019/4/25 17:14
 */
@EqualsAndHashCode(callSuper = true)
@Data
public abstract class AbstractTreeEntity<T extends Model<T>> extends AbstractDataEntity<T> {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * varchar(36) NULL父id
     */
    @TableField(value = "parent_id")
    protected Integer parentId;

    /**
     * 节点层次（第一层，第二层，第三层....）
     */
    protected Integer level;

    // @Length(max = 1000, message = "路径长度必须介于 1 和 1000 之间")
    /**
     * varchar(2000) NULL路径
     */
    @TableField(value = "parent_ids")
    protected String parentIds;

    /**
     * int(11) NULL排序
     */
    protected Integer sort;

    @TableField(exist = false)
    protected List<T> children = Lists.newArrayList();

    @TableField(exist = false)
    protected T parentTree;

    protected AbstractTreeEntity() {
        super();
        this.sort = 30;
    }


    public AbstractTreeEntity(Integer id) {
        super(id);
    }

}
