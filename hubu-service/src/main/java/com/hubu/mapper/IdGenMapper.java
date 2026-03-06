package com.hubu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hubu.entity.IdGen;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author fengx
 * @since 2019-02-22
 */
public interface IdGenMapper extends BaseMapper<IdGen> {
    // 带行锁的查询
    // 修正：返回 IdGen，而非 void
    IdGen selectByIdForUpdate(@Param("id") String seqId);

    // 修正：返回 int（影响行数），参数用 @Param 明确
    int updateByIdWithVersion(@Param("et") IdGen idGen);

    // 修正：返回 IdGen，而非 void
    IdGen refresh(@Param("id") String seqId);
}
