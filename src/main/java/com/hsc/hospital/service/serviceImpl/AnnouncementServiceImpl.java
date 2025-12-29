package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.entity.po.Announcement;
import com.hsc.hospital.mapper.AnnouncementMapper;
import com.hsc.hospital.service.AnnouncementService;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Override
    public List<Announcement> getAnnouncementList(String targetType) {
        QueryWrapper<Announcement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);

        if ("doctor".equals(targetType) || "patient".equals(targetType)) {
            queryWrapper.and(wrapper -> wrapper.eq("target_type", targetType).or().eq("target_type", "all"));
        } else {
            queryWrapper.eq("target_type", "all");
        }

        queryWrapper.orderByDesc("publish_time");
        return this.list(queryWrapper);
    }

    @Override
    public boolean addAnnouncement(Announcement announcement) {
        announcement.setPublishTime(new Date());
        announcement.setStatus(1);
        return this.save(announcement);
    }

    @Override
    public boolean deleteAnnouncement(Integer id) {
        Announcement announcement = new Announcement();
        announcement.setId(id);
        announcement.setStatus(0);
        return this.updateById(announcement);
    }
}
