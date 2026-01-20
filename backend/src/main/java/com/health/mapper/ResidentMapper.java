package com.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.health.entity.Resident;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ResidentMapper extends BaseMapper<Resident> {
}
