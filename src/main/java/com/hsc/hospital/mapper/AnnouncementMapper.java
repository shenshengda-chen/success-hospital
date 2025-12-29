package com.hsc.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsc.hospital.entity.po.Announcement;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {
}