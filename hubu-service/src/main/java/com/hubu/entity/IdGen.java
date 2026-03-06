package com.hubu.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;


/**
 * <p>
 * 主键生成器实体
 * </p>
 *
 * @author fengx
 * @since 2019-02-22
 */
@EqualsAndHashCode(callSuper = false)
@TableName("id_gen")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IdGen implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关键实体的sequenceId
     */
    @TableId
    private String sequenceId;

    /**
     * id-name
     */
    private String name;

    /**
     * 摘要说明
     */
    private String summary;

    /**
     * 日期格式 主键的格式化模板（如 {1,date,yyyyMMdd}{0,number,0000}），用于生成 “带格式的字符串主键”
     */
    private String idFormat;

    /**
     * 最后更新值
     */
    private Long lastIdValue;

    /**
     * 开始值
     */
    private Long startValue;

    /**
     * 主键最大长度 主键的最大长度限制，用于约束生成的主键字符串长度（防止超出数据库字段长度）
     */
    private Integer size;

    /**
     * 主键增长步长
     */
    private Integer step;

    /**
     * 复位周期（0=不复位，1=按年，2=按月，3=按周，5=按日）
     */
    private Integer resetCycle;

    /**
     * 最后更新时间
     */
    private Long lastUpdate;

    /**
     * 版本号（用于乐观锁控制）
     */
    @Version
    private Integer version;


    @Override
    public IdGen clone() {
        IdGen cv;
        try {
            cv = (IdGen) super.clone();
            return cv;
        } catch (Exception e) {
            // NOP
        }
        cv = new IdGen();
        cv.idFormat = idFormat;
        cv.lastUpdate = lastUpdate;
        cv.step = step;
        cv.lastIdValue = lastIdValue;
        cv.sequenceId = sequenceId;
        cv.size = size;
        cv.name = name;
        cv.summary = summary;
        cv.version = version;
        return cv;
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this,
                JSONWriter.Feature.WriteNulls,          // 对应 WriteMapNullValue（输出Map的空值）
                JSONWriter.Feature.WriteNullStringAsEmpty  // 对应 WriteNullStringAsEmpty（空字符串输出为""）
        );
    }

}
