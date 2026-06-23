package com.hsc.hospital.controller;

import com.hsc.hospital.common.R;
import com.hsc.hospital.entity.dto.request.AddAnnouncementRequest;
import com.hsc.hospital.entity.vo.AnnouncementListVo;
import com.hsc.hospital.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/list")
    public R<AnnouncementListVo> getAnnouncementList(@RequestParam(required = false) String targetType) {
        AnnouncementListVo result = announcementService.getAnnouncementList(targetType);
        return R.ok("获取公告列表成功", result);
    }

    @PostMapping("/add")
    public R addAnnouncement(@RequestBody AddAnnouncementRequest request) {
        boolean result = announcementService.addAnnouncement(request);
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
