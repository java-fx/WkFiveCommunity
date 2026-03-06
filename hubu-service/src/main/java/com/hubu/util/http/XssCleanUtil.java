package com.hubu.util.http;

import org.springframework.web.util.HtmlUtils;

import java.lang.reflect.Field;
import java.util.*;

/**
 * XSS注入注入防护工具类
 * 用于对实体类的所有字段进行HTML特殊字符转义，防止XSS攻击
 */
public class XssCleanUtil {

    /**
     * 对实体类的所有字段进行XSS过滤
     * @param object 待处理的实体对象
     * @param <T> 实体类型
     * @return 过滤后的实体对象（原对象会被修改，也可返回新对象）
     */
    public static <T> T cleanObject(T object) {
        if (object == null) {
            return null;
        }

        // 处理集合类型
        if (object instanceof Collection<?>) {
            Collection<?> collection = (Collection<?>) object;
            collection.forEach(item -> cleanObject(item));
            return object;
        }

        // 处理数组类型
        if (object.getClass().isArray()) {
            Object[] array = (Object[]) object;
            Arrays.stream(array).forEach(item -> cleanObject(item));
            return object;
        }

        // 处理Map类型
        if (object instanceof Map<?, ?>) {
            Map<?, ?> map = (Map<?, ?>) object;
            map.forEach((key, value) -> {
                if (value instanceof String) {
                    ((Map) map).put(key, HtmlUtils.htmlEscape((String) value));
                } else {
                    cleanObject(value);
                }
            });
            return object;
        }

        // 处理基本类型包装类和字符串（直接返回）
        if (isPrimitiveOrWrapper(object.getClass()) || object instanceof String) {
            return object;
        }

        // 反射处理实体类字段
        Field[] fields = object.getClass().getDeclaredFields();
        for (Field field : fields) {
            // 设置字段可访问
            field.setAccessible(true);

            try {
                Object fieldValue = field.get(object);
                if (fieldValue == null) {
                    continue;
                }

                // 处理字符串类型字段：直接转义
                if (fieldValue instanceof String) {
                    String escapedValue = HtmlUtils.htmlEscape((String) fieldValue);
                    field.set(object, escapedValue);
                }
                // 处理集合类型字段：递归处理
                else if (fieldValue instanceof Collection<?>) {
                    cleanObject(fieldValue);
                }
                // 处理数组类型字段：递归处理
                else if (fieldValue.getClass().isArray()) {
                    cleanObject(fieldValue);
                }
                // 处理Map类型字段：递归处理
                else if (fieldValue instanceof Map<?, ?>) {
                    cleanObject(fieldValue);
                }
                // 处理自定义对象类型：递归处理
                else if (!isPrimitiveOrWrapper(fieldValue.getClass())) {
                    cleanObject(fieldValue);
                }
                // 基本类型不处理
            } catch (IllegalAccessException e) {
                // 忽略反射访问异常（通常是不可访问的字段）
                continue;
            }
        }

        return object;
    }

    /**
     * 判断是否为基本类型或包装类
     */
    private static boolean isPrimitiveOrWrapper(Class<?> clazz) {
        if (clazz.isPrimitive()) {
            return true;
        }
        Set<Class<?>> wrapperTypes = new HashSet<>(Arrays.asList(
                Boolean.class, Character.class, Byte.class, Short.class,
                Integer.class, Long.class, Float.class, Double.class, Void.class
        ));
        return wrapperTypes.contains(clazz);
    }
}

