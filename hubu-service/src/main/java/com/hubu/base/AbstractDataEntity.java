package com.hubu.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hubu.entity.User;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Date;

/**
 * <p>
 * 抽象数据实体,主要定义了创建人,创建日期,更新日期,备注等共同属性字段
 * </p>
 *
 * @author : fengx
 * @version 1.0
 * @since : 2019/4/25 17:14
 */
@EqualsAndHashCode(callSuper = true)
@Data
public abstract class AbstractDataEntity<T extends Model<T>> extends BaseEntity<T> {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 创建人
     */
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    protected Integer createId;

    /**
     * 创建日期
     */
    @TableField(value = "create_date", fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date createDate;

    /**
     * 更新者
     */
    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    protected Integer updateId;

    /**
     * 更新日期
     */
    @TableField(value = "update_date", fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date updateDate;

    /**
     * 删除标记（Y：正常；N：删除；A：审核；）
     */
    @TableField(value = "del_flag")
    protected boolean delFlag;

    /**
     * 备注 @TableField(strategy= FieldStrategy.IGNORED)
     */
    @TableField(value = "remarks")
    protected String remarks;

    /**
     * 创建着
     */
    @TableField(exist = false)
    protected transient User createUser;

    /**
     * 创建着
     */
    @TableField(exist = false)
    protected String createUserName;

    /**
     * 修改者
     */
    @TableField(exist = false)
    protected transient User updateUser;

    /**
     * 修改者
     */
    @TableField(exist = false)
    protected String updateUserName;


    protected AbstractDataEntity() {
        super();
        this.delFlag = false;
    }

    AbstractDataEntity(Integer id) {
        super(id);
    }


}
