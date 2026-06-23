package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.CacheTtlConstants;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.entity.convert.AnnouncementConvert;
import com.hsc.hospital.entity.dto.request.AddAnnouncementRequest;
import com.hsc.hospital.entity.po.Announcement;
import com.hsc.hospital.entity.vo.AnnouncementListVo;
import com.hsc.hospital.mapper.AnnouncementMapper;
import com.hsc.hospital.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    private final HospitalCacheService hospitalCacheService;
    private final CacheEvictService cacheEvictService;
    private final AnnouncementConvert announcementConvert;

    @Override
    public AnnouncementListVo getAnnouncementList(String targetType) {
        String cacheTargetType = resolveCacheTargetType(targetType);
        List<Announcement> announcements = hospitalCacheService.getOrLoadList(
                CacheKeyConstants.noticeList(cacheTargetType),
                Announcement.class,
                () -> loadAnnouncementList(targetType),
                CacheTtlConstants.NOTICE_LIST
        );
        return announcementConvert.toListVo(announcements);
    }

    private String resolveCacheTargetType(String targetType) {
        if ("doctor".equals(targetType) || "patient".equals(targetType)) {
            return targetType;
        }
        return "all";
    }

    private List<Announcement> loadAnnouncementList(String targetType) {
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
    public boolean addAnnouncement(AddAnnouncementRequest request) {
        Announcement announcement = announcementConvert.toPo(request);
        announcement.setPublishTime(new Date());
        announcement.setStatus(1);
        boolean saved = this.save(announcement);
        if (saved) {
            cacheEvictService.evictAllNoticeLists();
        }
        return saved;
    }

    @Override
    public boolean deleteAnnouncement(Integer id) {
        Announcement announcement = new Announcement();
        announcement.setId(id);
        announcement.setStatus(0);
        boolean deleted = this.updateById(announcement);
        if (deleted) {
            cacheEvictService.evictAllNoticeLists();
        }
        return deleted;
    }
}
