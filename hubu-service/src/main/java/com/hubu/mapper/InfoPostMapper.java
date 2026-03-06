package com.hubu.mapper;

import com.hubu.entity.InfoPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InfoPostMapper {
    List<InfoPost> selectPublished(@Param("type") String type);

    List<InfoPost> selectAllAdmin();

    InfoPost selectById(@Param("id") Long id);

    int insert(InfoPost post);

    int update(InfoPost post);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);
}
