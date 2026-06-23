package com.hsc.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hsc.hospital.entity.dto.request.AddAnnouncementRequest;
import com.hsc.hospital.entity.po.Announcement;
import com.hsc.hospital.entity.vo.AnnouncementListVo;

public interface AnnouncementService extends IService<Announcement> {
    AnnouncementListVo getAnnouncementList(String targetType);
    boolean addAnnouncement(AddAnnouncementRequest request);
    boolean deleteAnnouncement(Integer id);
}
