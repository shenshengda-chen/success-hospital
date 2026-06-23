package com.hsc.hospital.controller;

import com.hsc.hospital.entity.dto.request.UpdateDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdatePasswordRequest;
import com.hsc.hospital.entity.vo.DoctorPageVo;
import com.hsc.hospital.entity.vo.OrderVo;
import com.hsc.hospital.entity.vo.PatientVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;
import com.hsc.hospital.service.OrderService;
import com.hsc.hospital.service.PatientUserService;
import com.hsc.hospital.common.R;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.annotation.RateLimitIdSource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


// 医生相关 控制层
@Slf4j
@RestController
@RequestMapping("doctor")
@RequiredArgsConstructor
public class DoctorUserController {

    private final DoctorUserService doctorUserService;

    private final OrderService orderService;

    private final PatientUserService patientUserService;

    /**
     * 医生登录
     *
     * @param dId       医生id (账号)
     * @param dPassword 密码
     * @return 医生用户信息
     */
    @RateLimit(qps = 10, idSource = RateLimitIdSource.REQUEST_PARAM, idKey = "dId",
            message = "登录尝试过于频繁，请稍后再试")
    @RequestMapping(value = "login", method = RequestMethod.POST)
    public R<DoctorUserVo> login(
            @RequestParam(value = "dId") Integer dId,
            @RequestParam(value = "dPassword") String dPassword
    ) {
        //登录医生
        DoctorUserVo doctorVo = doctorUserService.login(dId, dPassword);

        if (doctorVo == null) {
            return R.error("登录失败，密码或账号错误");
        }

        return R.ok(doctorVo);
    }

    /**
     * 查看医生当天挂号
     *
     * @param dId    医生id
     * @param oStart 日期时间
     * @return 挂号数据
     */
    @RequestMapping("findOrderByNull")
    public R<List<OrderVo>> findOrderByNull(
            @Param(value = "dId") Integer dId,
            @RequestParam(value = "oStart") String oStart) {

        return R.ok(orderService.findOrderByNull(dId, oStart));
    }

    /**
     * 查询患者信息
     *
     * @param pId 患者id
     * @return 患者信息
     */
    @RequestMapping("findPatientById")
    public R<PatientVo> findPatientById(Integer pId) {
        return R.ok(patientUserService.findPatientById(pId));
    }

    /**
     * 通过科室查询所有医生信息 - 分页
     *
     * @param pageNum     分页页面
     * @param pageSize    分页大小
     * @param dName       医生名字
     * @param arrangeDate 排班时间
     * @param dSection    科室
     * @return 医生信息
     */
    @RequestMapping("findDoctorBySectionPage")
    public R<DoctorPageVo> findDoctorBySectionPage(
            @RequestParam(value = "pageNumber") Integer pageNum,
            @RequestParam(value = "size") Integer pageSize,
            @RequestParam(value = "query") String dName,
            @RequestParam(value = "arrangeDate") String arrangeDate,
            @RequestParam(value = "dSection") String dSection
    ) {
        return R.ok(doctorUserService.findDoctorBySectionPage(pageNum, pageSize, dName, arrangeDate, dSection));
    }

    /**
     * 更新评价
     *
     * @param dId   医生id
     * @param dStar 评分
     * @return 结果
     */
    @RequestMapping("updateStar")
    public R<Boolean> updateStar(Integer dId, Double dStar) {
        if (doctorUserService.updateStar(dId, dStar)) {
            return R.ok("评价成功");
        }

        return R.error("评价失败");
    }
    /**
     * 更新医生个人信息
     *
     * @param request 医生信息
     * @return 结果
     */
    @RequestMapping(value = "updateDoctorInfo", method = RequestMethod.POST)
    public R<Boolean> updateDoctorInfo(@RequestBody UpdateDoctorRequest request) {
        if (doctorUserService.updateDoctor(request)) {
            return R.ok("更新成功");
        }
        return R.error("更新失败");
    }

    @PostMapping("/updatePassword")
    public R updatePassword(@RequestBody UpdatePasswordRequest request) {
        log.info("医生密码更新请求，医生ID：{}", request.getId());

        if (BooleanUtils.isTrue(doctorUserService.updatePasswordWithVerify(request))) {
            log.info("密码更新成功，医生ID：{}", request.getId());
            return R.ok("密码更新成功");
        }

        log.error("密码更新失败，医生ID：{}", request.getId());
        return R.error("密码更新失败，请检查旧密码或新密码是否符合要求");
    }


}
