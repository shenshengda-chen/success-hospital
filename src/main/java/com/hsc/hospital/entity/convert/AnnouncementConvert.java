package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddAnnouncementRequest;
import com.hsc.hospital.entity.po.Announcement;
import com.hsc.hospital.entity.vo.AnnouncementListVo;
import com.hsc.hospital.entity.vo.AnnouncementVo;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AnnouncementConvert {

    public AnnouncementVo toVo(Announcement announcement) {
        if (announcement == null) {
            return null;
        }
        AnnouncementVo vo = new AnnouncementVo();
        vo.setId(announcement.getId());
        vo.setTitle(announcement.getTitle());
        vo.setContent(announcement.getContent());
        vo.setPublisherId(announcement.getPublisherId());
        vo.setPublisherName(announcement.getPublisherName());
        vo.setTargetType(announcement.getTargetType());
        vo.setPublishTime(announcement.getPublishTime());
        vo.setStatus(announcement.getStatus());
        return vo;
    }

    public List<AnnouncementVo> toVoList(List<Announcement> announcements) {
        if (announcements == null || announcements.isEmpty()) {
            return Collections.emptyList();
        }
        return announcements.stream().map(this::toVo).collect(Collectors.toList());
    }

    public AnnouncementListVo toListVo(List<Announcement> announcements) {
        AnnouncementListVo listVo = new AnnouncementListVo();
        listVo.setAnnouncementList(toVoList(announcements));
        return listVo;
    }

    public Announcement toPo(AddAnnouncementRequest request) {
        if (request == null) {
            return null;
        }
        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setPublisherId(request.getPublisherId());
        announcement.setPublisherName(request.getPublisherName());
        announcement.setTargetType(request.getTargetType());
        return announcement;
    }
}
