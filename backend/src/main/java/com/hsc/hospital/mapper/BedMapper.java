package com.hsc.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsc.hospital.entity.po.Bed;
import org.apache.ibatis.annotations.Mapper;

// 病床 持久层（mapper）
@Mapper
public interface BedMapper extends BaseMapper<Bed> {}
