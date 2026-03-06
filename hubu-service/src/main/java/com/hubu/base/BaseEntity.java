package com.hubu.base;


import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * <p>
 * 抽象数据实体,主要定义了主键ID共同字段
 * </p>
 *
 * @author : fengx
 * @version 1.0
 * @since : 2019/4/25 17:14
 */
@Data
public class BaseEntity<T extends Model<T>> extends Model<T> {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * table主键ID
     */
    @TableId
    protected Integer id;

    BaseEntity() {
    }

    @Override
    public Serializable pkVal() {
        return this.id;
    }


    BaseEntity(Integer id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (!getClass().equals(obj.getClass())) {
            return false;
        }
        BaseEntity<?> that = (BaseEntity<?>) obj;
        return null != this.getId() && this.getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
