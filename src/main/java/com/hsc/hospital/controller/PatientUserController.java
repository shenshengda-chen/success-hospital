package com.hsc.hospital.controller;

import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.po.Patient;
import com.hsc.hospital.entity.vo.DoctorListVo;
import com.hsc.hospital.entity.vo.user.PatientUserVo;
import com.hsc.hospital.service.OrderService;
import com.hsc.hospital.service.PatientUserService;
import com.hsc.hospital.utils.PdfUtil;
import com.hsc.hospital.common.R;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.annotation.RateLimitIdSource;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;


@Slf4j//  病患相关 控制层
@RestController
@RequestMapping("patient")
@RequiredArgsConstructor
public class PatientUserController {

    private final DoctorUserService doctorUserService;

    private final PatientUserService patientUserService;

    private final OrderService orderService;

    /**
     * 病患登录
     *
     * @param pId       病患id（账号）
     * @param pPassword 密码
     * @return 病患信息
     */
    @RateLimit(qps = 10, idSource = RateLimitIdSource.REQUEST_PARAM, idKey = "pId",
            message = "登录尝试过于频繁，请稍后再试")
    @RequestMapping(value = "login", method = RequestMethod.POST)
    public R<PatientUserVo> login(
            @RequestParam(value = "pId") Integer pId,
            @RequestParam(value = "pPassword") String pPassword
    ) {
        //登录病患
        PatientUserVo patientVo = patientUserService.login(pId, pPassword);

        if (patientVo == null) {
            return R.error("登录失败，密码或账号错误");
        }

        return R.ok(patientVo);
    }

    /**
     * 通过科室查询医生
     *
     * @param dSection 科室
     * @return 医生列表
     */
    @RequestMapping("findDoctorBySection")
    public R<DoctorListVo> findDoctorBySection(@RequestParam(value = "dSection") String dSection) {
        return R.ok(doctorUserService.findDoctorBySection(dSection));
    }

    /**
     * 查询全部科室列表
     */
    @RequestMapping("findAllSections")
    public R<List<String>> findAllSections() {
        return R.ok(doctorUserService.findAllSections());
    }

    /**
     * 添加挂号单
     *
     * @param order 挂号单信息
     * @param arId  排班id
     * @return 结果
     */
    @RateLimit(qps = 30, idSource = RateLimitIdSource.JWT, idKey = "pId",
            message = "挂号请求过于频繁，请稍后再试")
    @RequestMapping("addOrder")
    public R<Boolean> addOrder(Orders order, String arId) {
        orderService.addOrder(order, arId);
        return R.ok("挂号成功");
    }

    /**
     * 查询病患挂号
     *
     * @param pId 病患id
     * @return 挂号信息
     */
    @RequestMapping("findOrderByPid")
    public R<List<Orders>> findOrderByPid(@RequestParam(value = "pId") Integer pId) {
        return R.ok(orderService.findOrderByPid(pId));
    }

    /**
     * 添加病患
     *
     * @param patient 病患信息
     * @return 结果
     */
    @RateLimit(qps = 5, idSource = RateLimitIdSource.METHOD_ARG, idKey = "pId",
            message = "注册请求过于频繁，请稍后再试")
    @RequestMapping("addPatient")
    public R<Boolean> addPatient(Patient patient) {
        if (BooleanUtils.isTrue(patientUserService.addPatient(patient))) {
            return R.ok("添加成功");
        }

        return R.error("添加失败");
    }

    /**
     * 导出挂号单pdf
     *
     * @param response httpResponse
     * @param oId      挂号单id
     * @throws Exception 异常
     */
    @GetMapping("/pdf")
    public void exportPDF(HttpServletResponse response, Integer oId) throws Exception {
        Orders order = orderService.findOrderByOid(oId);
        //导出pdf
        PdfUtil.exportPatientOrder(response, order);
    }

    /**
     * 统计患者年龄分布
     *
     * @return 年龄分布
     */
    @RequestMapping("patientAge")
    public R<List<Integer>> patientAge() {
        return R.ok(patientUserService.patientAge());
    }
    /**
     * 更新患者个人信息
     *
     * @param patient 患者信息
     * @return 结果
     */
    @RequestMapping(value = "updatePatientInfo", method = RequestMethod.POST)
    public R<Boolean> updatePatientInfo(@RequestBody Patient patient) {
        if (patientUserService.updatePatient(patient)) {
            return R.ok("更新成功");
        }
        return R.error("更新失败");
    }

    /**
     * 更新患者密码
     *
     * @param request 请求参数（包含id、oldPassword、newPassword）
     * @return 结果
     */
    @PostMapping("/updatePassword")
    public R updatePassword(@RequestBody Map<String, String> request) {
        Integer pId = Integer.valueOf(request.get("id"));
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");

        log.info("患者密码更新请求，患者ID：{}", pId);

        if (StringUtils.isBlank(newPassword)) {
            return R.error("新密码不能为空");
        }

        if (newPassword.length() < 6) {
            return R.error("新密码长度不能少于6位");
        }

        Patient patient = patientUserService.findPatientById(pId);
        if (patient == null) {
            log.warn("患者不存在，ID：{}", pId);
            return R.error("患者不存在");
        }

        String oldPasswordMd5 = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!patient.getPPassword().equals(oldPasswordMd5)) {
            log.warn("旧密码验证失败，患者ID：{}", pId);
            return R.error("旧密码错误");
        }

        String newPasswordMd5 = DigestUtils.md5DigestAsHex(newPassword.getBytes());
        boolean result = patientUserService.updatePassword(pId, newPasswordMd5);

        if (result) {
            log.info("密码更新成功，患者ID：{}", pId);
            return R.ok("密码更新成功");
        }
        log.error("密码更新失败，患者ID：{}", pId);
        return R.error("密码更新失败，可能是患者ID不存在");
    }



}
