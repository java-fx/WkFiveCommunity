package com.hubu.util.handle;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

public class SetTypeHandler<T>  extends BaseTypeHandler<Set<T>> {

// 插入时：将Set转换为JSON字符串
@Override
public void setNonNullParameter(PreparedStatement ps, int i, Set<T> parameter, JdbcType jdbcType) throws SQLException {
    ps.setString(i, JSON.toJSONString(parameter));
}

// 查询时：将JSON字符串字符串字符串转换为Set<T>
@Override
public Set<T> getNullableResult(ResultSet rs, String columnName) throws SQLException {
    String json = rs.getString(columnName);
    if (json == null) {
        return null;
    }
    // 明确指定反序列化的目标类型为Set<T>
    return JSON.parseObject(json, new TypeReference<>() {
    });
}

// 以下两个方法逻辑相同，处理其他查询场景
@Override
public Set<T> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
    String json = rs.getString(columnIndex);
    return json != null ? JSON.parseObject(json, new TypeReference<>() {
    }) : null;
}

@Override
public Set<T> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
    String json = cs.getString(columnIndex);
    return json != null ? JSON.parseObject(json, new TypeReference<>() {
    }) : null;
}
}
