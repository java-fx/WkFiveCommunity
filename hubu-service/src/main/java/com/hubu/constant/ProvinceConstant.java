package com.hubu.constant;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 定义全国各省直辖市的常量
 * </p>
 *
 * @author : fengx
 * @version 1.0
 * @since : 2019/6/13 15:09
 */
public class ProvinceConstant {

    private static Map<String, String> PROVINCE = Maps.newHashMap();

    static {
        PROVINCE.put("beijing", "北京市");
        PROVINCE.put("shanghai", "上海市");
        PROVINCE.put("tianjin", "天津市");
        PROVINCE.put("chongqing", "重庆市");
        PROVINCE.put("xianggang", "香港市");
        PROVINCE.put("aomen", "澳门市");
        PROVINCE.put("anhui", "安徽省");
        PROVINCE.put("fujian", "福建省");
        PROVINCE.put("guangdong", "广东省");
        PROVINCE.put("guangxi", "广西壮族自治区");
        PROVINCE.put("guizhou", "贵州省");
        PROVINCE.put("gansu", "甘肃省");
        PROVINCE.put("hainan", "海南省");
        PROVINCE.put("hebei", "河北省");
        PROVINCE.put("henan", "河南省");
        PROVINCE.put("heilongjiang", "黑龙江省");
        PROVINCE.put("hubei", "湖北省");
        PROVINCE.put("hunan", "湖南省");
        PROVINCE.put("jilin", "吉林省");
        PROVINCE.put("jiangsu", "江苏省");
        PROVINCE.put("jiangxi", "江西省");
        PROVINCE.put("liaoning", "辽宁省");
        PROVINCE.put("neimenggu", "内蒙古自治区");
        PROVINCE.put("ningxia", "宁夏回族自治区");
        PROVINCE.put("qinghai", "青海省");
        PROVINCE.put("shaanxi", "陕西省");
        PROVINCE.put("shanxi", "山西省");
        PROVINCE.put("shandong", "山东省");
        PROVINCE.put("sichuan", "四川省");
        PROVINCE.put("taiwan", "台湾省");
        PROVINCE.put("xizang", "西藏自治区");
        PROVINCE.put("xinjiang", "新疆维吾尔自治区");
        PROVINCE.put("yunnan", "云南省");
        PROVINCE.put("zhejiang", "浙江省");
        PROVINCE.put("xiehui", "协会");
    }

    public static List<String> AREAS = Lists.newArrayList("河北", "山西", "辽宁", "吉林",
            "江苏", "浙江", "安徽", "福建", "江西",
            "山东", "河南", "湖北", "湖南", "广东",
            "海南", "四川", "贵州", "云南", "陕西",
            "黑龙江", "甘肃", "青海", "台湾", "内蒙古",
            "广西", "西藏", "宁夏", "新疆", "北京",
            "天津", "上海", "重庆", "香港", "澳门");


    public static String getProvince(String key) {
        return PROVINCE.get(key);
    }
}
