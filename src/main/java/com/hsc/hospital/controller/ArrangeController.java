package com.hsc.hospital.controller;

import com.hsc.hospital.entity.dto.request.AddArrangeRequest;
import com.hsc.hospital.entity.vo.ArrangeVo;
import com.hsc.hospital.service.ArrangeService;
import com.hsc.hospital.common.R;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


// 排班相关 控制层
@RestController
@RequestMapping("/arrange")
@RequiredArgsConstructor
public class ArrangeController {

    private final ArrangeService arrangeService;

    /**
     * 通过日期查询排班
     *
     * @param arTime   排班时间
     * @param dSection 科室
     * @return 排班信息
     */
    @RequestMapping("findByTime")
    public R<List<ArrangeVo>> findArrange(
            @RequestParam(value = "arTime") String arTime,
            @RequestParam(value = "dSection") String dSection
    ) {
        return R.ok(arrangeService.findArrange(arTime, dSection));
    }

    /**
     * 添加排班
     *
     * @param request 排班信息
     * @return 结果
     */
    @RequestMapping("addArrange")
    public R<Boolean> addArrange(AddArrangeRequest request) {
        if (BooleanUtils.isTrue(arrangeService.addArrange(request))) {
            return R.ok("添加排班成功");
        }

        return R.error("该医生该日已排班");
    }

    /**
     * 删除排班
     *
     * @param arId 排班id
     * @return 结果
     */
    @RequestMapping("deleteArrange")
    public R<Boolean> deleteArrange(String arId) {
        if (BooleanUtils.isTrue(arrangeService.deleteArrange(arId))){
            return R.ok("删除排班成功");
        }

        return R.error("排班信息不存在");
    }

}
