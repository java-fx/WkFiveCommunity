package com.hubu.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

/**
 * 支付信息实体类，映射Excel表格数据
 */
@Data
@HeadRowHeight(20)  // 表头行高
@ContentRowHeight(15)  // 内容行高
public class StudentExcelDTO {


    @ExcelProperty(value = "序号", index = 0)
    @ColumnWidth(15)
    @JSONField(serialize = false)
    private int index;


    @ExcelProperty(value = "姓(英文)", index = 1)
    @ColumnWidth(15)
    private String lastName;

    @ExcelProperty(value = "名(英文)", index = 2)
    @ColumnWidth(15)
    private String firstName;

    @ExcelProperty(value = "姓名（中文）", index = 3)
    @ColumnWidth(15)
    private String chineseName;


    @ExcelProperty(value = "国家", index = 4)
    @ColumnWidth(15)
    private String nationality;

    @ExcelProperty(value = "性别", index = 5)
    @ColumnWidth(20)
    private String gender;

    @ExcelProperty(value = "出生日期", index = 6)
    @ColumnWidth(25)
    @DateTimeFormat("yyyy-MM-dd")
    private String dateOfBirth;

    @ExcelProperty(value = "宗教", index = 7)
    @ColumnWidth(18)
    private String religion;

    @ExcelProperty(value = "工作单位", index = 8)
    @ColumnWidth(18)
    private String workUnit;

    @ExcelProperty(value = "职务", index = 9)
    @ColumnWidth(25)
    private String position;

    @ExcelProperty(value = "级别", index = 10)
    @ColumnWidth(15)
    private String level;

    @ExcelProperty(value = "护照号码", index = 11)
    @ColumnWidth(20)
    private String passportNumber;

    @ExcelProperty(value = "联系方式", index = 12)
    @ColumnWidth(18)
    private String contactNumber;

    @ExcelProperty(value = "手机", index = 13)
    @ColumnWidth(15)
    private String phoneNumber;

    @ExcelProperty(value = "邮箱", index = 14)
    @ColumnWidth(25)
    private String email;


    @ExcelProperty(value = "证书编号", index = 15)
    @ColumnWidth(30)
    private String certificateNumber;

    @ExcelProperty(value = "校徽编号", index = 16)
    @ColumnWidth(30)
    private String  schoolId;;


    @ExcelProperty(value = "项目编号", index = 17)
    @ColumnWidth(20)
    private String courseSerialNumber;

    @ExcelProperty(value = "项目名称", index = 18)
    @ColumnWidth(20)
    private String courseTitle;
    @ExcelProperty(value = "培训年度", index = 19)
    @ColumnWidth(20)
    private String trainingYear;
}
