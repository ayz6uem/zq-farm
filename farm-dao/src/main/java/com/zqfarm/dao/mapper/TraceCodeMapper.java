package com.zqfarm.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zqfarm.entity.TraceCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

@Mapper
public interface TraceCodeMapper extends BaseMapper<TraceCode> {

    @Select("SELECT * FROM trace_code WHERE code = #{code}")
    Optional<TraceCode> findByCode(@Param("code") String code);

    @Select("SELECT COUNT(*) FROM trace_code WHERE code = #{code}")
    int countByCode(@Param("code") String code);
}
