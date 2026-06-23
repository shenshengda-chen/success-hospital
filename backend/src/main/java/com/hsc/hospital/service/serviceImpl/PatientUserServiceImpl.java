package com.hsc.hospital.service.serviceImpl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.hsc.hospital.entity.convert.PatientConvert;
import com.hsc.hospital.entity.dto.request.AddPatientRequest;
import com.hsc.hospital.entity.dto.request.UpdatePasswordRequest;
import com.hsc.hospital.entity.dto.request.UpdatePatientRequest;
import com.hsc.hospital.entity.po.Patient;
import com.hsc.hospital.entity.vo.PatientPageVo;
import com.hsc.hospital.entity.vo.PatientVo;
import com.hsc.hospital.entity.vo.user.PatientUserVo;
import com.hsc.hospital.mapper.PatientUserMapper;
import com.hsc.hospital.service.PatientUserService;
import com.hsc.hospital.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("PatientService")
@RequiredArgsConstructor
public class PatientUserServiceImpl extends ServiceImpl<PatientUserMapper, Patient> implements PatientUserService {

    private final PatientUserMapper patientMapper;
    private final PatientConvert patientConvert;

    @Override
    public PatientUserVo login(Integer pId, String pPassword) {
        Patient patient = this.getById(pId);

        if (patient == null) {
            return null;
        }

        if (BooleanUtils.isFalse(
                (patient.getPPassword()).equals(DigestUtils.md5DigestAsHex(pPassword.getBytes()))
        )) {
            return null;
        }

        PatientUserVo userVo = new PatientUserVo();
        userVo.setPId(patient.getPId());
        userVo.setPName(patient.getPName());
        userVo.setPCard(patient.getPCard());
        userVo.setToken(generateToken(patient));

        return userVo;
    }

    @Override
    public PatientPageVo findPatientPage(Integer pageNum, Integer pageSize, String query) {
        Page<Patient> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Patient> lambdaQuery = Wrappers.<Patient>lambdaQuery()
                .like(Patient::getPName, query)
                .orderByDesc(Patient::getPState);

        IPage<Patient> iPage = this.page(page, lambdaQuery);

        PatientPageVo pageVo = new PatientPageVo();
        pageVo.populatePage(iPage, patientConvert.toVoList(iPage.getRecords()));

        return pageVo;
    }

    @Override
    public Boolean deletePatient(int pId) {
        Patient patient = new Patient();
        patient.setPId(pId);
        patient.setPState(0);

        return this.updateById(patient);
    }

    @Override
    public PatientVo findPatientById(Integer pId) {
        Patient patient = lambdaQuery().eq(Patient::getPId, pId).one();
        return patientConvert.toVo(patient);
    }

    @Override
    public Boolean addPatient(AddPatientRequest request) {
        Patient patient = patientConvert.toPo(request);

        Patient existPatient = lambdaQuery().eq(Patient::getPId, patient.getPId()).one();

        if (existPatient != null) {
            return null;
        }

        Integer birthYear = Integer.parseInt(
                StrUtil.sub(patient.getPBirthday(), 0, 4)
        );
        Integer currentYear = DateUtil.year(new Date());

        patient.setPPassword(DigestUtils.md5DigestAsHex(patient.getPPassword().getBytes()));
        patient.setPAge(currentYear - birthYear);
        patient.setPState(1);

        return this.save(patient);
    }

    @Override
    public List<Integer> patientAge() {
        List<Integer> ageList = new ArrayList<>();

        Integer age1 = this.patientMapper.patientAge(0, 9);
        Integer age2 = this.patientMapper.patientAge(10, 19);
        Integer age3 = this.patientMapper.patientAge(20, 29);
        Integer age4 = this.patientMapper.patientAge(30, 39);
        Integer age5 = this.patientMapper.patientAge(40, 49);
        Integer age6 = this.patientMapper.patientAge(50, 59);
        Integer age7 = this.patientMapper.patientAge(60, 69);
        Integer age8 = this.patientMapper.patientAge(70, 79);
        Integer age9 = this.patientMapper.patientAge(80, 89);
        Integer age10 = this.patientMapper.patientAge(90, 99);

        ageList.add(age1);
        ageList.add(age2);
        ageList.add(age3);
        ageList.add(age4);
        ageList.add(age5);
        ageList.add(age6);
        ageList.add(age7);
        ageList.add(age8);
        ageList.add(age9);
        ageList.add(age10);

        return ageList;
    }

    private String generateToken(Patient patient) {
        Map<String, String> doctorMap = Maps.newHashMap();
        doctorMap.put("pId", String.valueOf(patient.getPId()));
        doctorMap.put("pName", patient.getPName());
        doctorMap.put("pCard", patient.getPCard());
        return JwtUtil.generateToken(doctorMap);
    }

    @Override
    public Boolean updatePatient(UpdatePatientRequest request) {
        Patient patient = patientConvert.toPo(request);
        return this.updateById(patient);
    }

    @Override
    public Boolean updatePassword(Integer pId, String pPassword) {
        try {
            int affectedRows = patientMapper.updatePassword(pId, pPassword);
            return affectedRows > 0;
        } catch (Exception e) {
            log.error("更新患者密码失败，患者ID：{}", pId, e);
            return false;
        }
    }

    @Override
    public Boolean updatePasswordWithVerify(UpdatePasswordRequest request) {
        if (request == null || request.getId() == null) {
            return false;
        }

        Integer pId = request.getId();
        String oldPassword = request.getOldPassword();
        String newPassword = request.getNewPassword();

        if (StringUtils.isBlank(newPassword) || newPassword.length() < 6) {
            return false;
        }

        Patient patient = lambdaQuery().eq(Patient::getPId, pId).one();
        if (patient == null) {
            return false;
        }

        String oldPasswordMd5 = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!patient.getPPassword().equals(oldPasswordMd5)) {
            return false;
        }

        String newPasswordMd5 = DigestUtils.md5DigestAsHex(newPassword.getBytes());
        return updatePassword(pId, newPasswordMd5);
    }
}
