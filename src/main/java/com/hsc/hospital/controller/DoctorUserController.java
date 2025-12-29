package com.hsc.hospital.controller;

import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.po.Patient;
import com.hsc.hospital.entity.vo.DoctorPageVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;
import com.hsc.hospital.service.OrderService;
import com.hsc.hospital.service.PatientUserService;
import com.hsc.hospital.common.R;
import com.hsc.hospital.service.DoctorUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;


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
    public R<List<Orders>> findOrderByNull(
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
    public R<Patient> findPatientById(Integer pId) {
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
     * @param doctor 医生信息
     * @return 结果
     */
    @RequestMapping(value = "updateDoctorInfo", method = RequestMethod.POST)
    public R<Boolean> updateDoctorInfo(@RequestBody Doctor doctor) {
        if (doctorUserService.updateDoctor(doctor)) {
            return R.ok("更新成功");
        }
        return R.error("更新失败");
    }

    // DoctorController.java 的 updatePassword 方法
    @PostMapping("/updatePassword")
    public R updatePassword(@RequestBody Map<String, String> request) {
        try {
            // 获取请求参数
            Integer dId = Integer.valueOf(request.get("dId"));
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");

            log.info("医生密码更新请求，医生ID：{}", dId);

            // 验证新密码不为空
            if (StringUtils.isBlank(newPassword)) {
                return R.error("新密码不能为空");
            }

            // 验证新密码长度
            if (newPassword.length() < 6) {
                return R.error("新密码长度不能少于6位");
            }

            // 查询医生信息
            Doctor doctor = doctorUserService.findDoctor(dId);
            if (doctor == null) {
                log.warn("医生不存在，ID：{}", dId);
                return R.error("医生不存在");
            }

            // 验证旧密码
            String oldPasswordMd5 = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
            if (!doctor.getDPassword().equals(oldPasswordMd5)) {
                log.warn("旧密码验证失败，医生ID：{}", dId);
                return R.error("旧密码错误");
            }

            // 加密新密码
            String newPasswordMd5 = DigestUtils.md5DigestAsHex(newPassword.getBytes());

            // 更新密码
            boolean result = doctorUserService.updatePassword(dId, newPasswordMd5);
            log.info("旧密码MD5: {}", oldPasswordMd5);
            log.info("数据库密码MD5: {}", doctor.getDPassword());
            log.info("新密码MD5: {}", newPasswordMd5);

            if (result) {
                log.info("密码更新成功，医生ID：{}", dId);
                return R.ok("密码更新成功");
            } else {
                log.error("密码更新失败，医生ID：{}", dId);
                return R.error("密码更新失败，可能是医生ID不存在");
            }
        } catch (NumberFormatException e) {
            log.error("医生ID格式错误", e);
            return R.error("医生ID格式错误");
        } catch (Exception e) {
            log.error("密码更新异常", e);
            return R.error("系统异常");
        }
    }


}
