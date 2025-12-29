package com.hsc.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hsc.hospital.entity.po.Announcement;
import java.util.List;

public interface AnnouncementService extends IService<Announcement> {

    // 获取公告列表（按时间倒序）
    List<Announcement> getAnnouncementList(String targetType);

    // 添加公告
    boolean addAnnouncement(Announcement announcement);

    // 删除公告
    boolean deleteAnnouncement(Integer id);
}
