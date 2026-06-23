package com.hsc.hospital.controller;

import com.hsc.hospital.common.R;
import com.hsc.hospital.entity.po.Announcement;
import com.hsc.hospital.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/list")
    public R getAnnouncementList(@RequestParam(required = false) String targetType) {
        List<Announcement> announcementList = announcementService.getAnnouncementList(targetType);
        Map<String, Object> result = new HashMap<>();
        result.put("announcementList", announcementList);
        return R.ok("获取公告列表成功", result);
    }

    @PostMapping("/add")
    public R addAnnouncement(@RequestBody Announcement announcement) {
        boolean result = announcementService.addAnnouncement(announcement);
        if (result) {
            return R.ok("公告发布成功");
        }
        return R.error("公告发布失败");
    }

    @DeleteMapping("/delete/{id}")
    public R deleteAnnouncement(@PathVariable Integer id) {
        boolean result = announcementService.deleteAnnouncement(id);
        if (result) {
            return R.ok("公告删除成功");
        }
        return R.error("公告删除失败");
    }
}
