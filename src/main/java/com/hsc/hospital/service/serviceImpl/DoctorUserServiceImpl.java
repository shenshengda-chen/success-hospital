package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.CacheTtlConstants;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.entity.convert.DoctorConvert;
import com.hsc.hospital.entity.dto.request.AddDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdateDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdatePasswordRequest;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.vo.DoctorListVo;
import com.hsc.hospital.entity.vo.DoctorPageVo;
import com.hsc.hospital.entity.vo.DoctorVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.util.List;
import java.util.Map;

@Slf4j
@Service("DoctorService")
@RequiredArgsConstructor
public class DoctorUserServiceImpl extends ServiceImpl<DoctorUserMapper, Doctor> implements DoctorUserService {

    private final DoctorUserMapper doctorUserMapper;
    private final ArrangeMapper arrangeMapper;
    private final HospitalCacheService hospitalCacheService;
    private final CacheEvictService cacheEvictService;
    private final DoctorConvert doctorConvert;

    @Override
    public DoctorUserVo login(Integer dId, String dPassword) {
        Doctor doctor = this.getById(dId);
        if (doctor == null) {
            return null;
        }
        if (BooleanUtils.isFalse(
                doctor.getDPassword().equals(DigestUtils.md5DigestAsHex(dPassword.getBytes()))
        )) {
            return null;
        }
        DoctorUserVo vo = new DoctorUserVo();
        vo.setDId(doctor.getDId());
        vo.setAName(doctor.getDName());
        vo.setToken(generateToken(doctor));
        return vo;
    }

    @Override
    public DoctorPageVo findDoctorPage(Integer pageNum, Integer pageSize, String query) {
        Page<Doctor> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Doctor> lambadaQuery = Wrappers.<Doctor>lambdaQuery()
                .like(Doctor::getDName, query)
                .orderByDesc(Doctor::getDState);

        IPage<Doctor> iPage = this.page(page, lambadaQuery);
        DoctorPageVo doctorVo = new DoctorPageVo();
        doctorVo.populatePage(iPage, doctorConvert.toVoList(iPage.getRecords()));
        return doctorVo;
    }

    @Override
    public DoctorVo findDoctor(Integer dId) {
        return doctorConvert.toVo(this.getById(dId));
    }

    @Override
    public Boolean addDoctor(AddDoctorRequest request) {
        Doctor doctor = doctorConvert.toPo(request);

        Doctor existDoctor = lambdaQuery()
                .eq(Doctor::getDId, doctor.getDId())
                .one();
        if (BooleanUtils.isFalse(existDoctor == null)) {
            return Boolean.FALSE;
        }
        String password = DigestUtils.md5DigestAsHex(doctor.getDPassword().getBytes());
        doctor.setDPassword(password);
        doctor.setDState(1);
        doctor.setDStar(0.00);
        doctor.setDPeople(0);
        boolean saved = this.save(doctor);
        if (saved) {
            cacheEvictService.evictDoctorRelated(null, doctor.getDSection());
        }
        return saved;
    }

    @Override
    public Boolean deleteDoctor(int dId) {
        Doctor existing = this.getById(dId);
        Doctor doctor = new Doctor();
        doctor.setDId(dId);
        doctor.setDState(0);
        boolean updated = this.updateById(doctor);
        if (updated && existing != null) {
            cacheEvictService.evictDoctorRelated(existing.getDSection(), existing.getDSection());
        }
        return updated;
    }

    @Override
    public Boolean updateDoctor(UpdateDoctorRequest request) {
        Doctor doctor = doctorConvert.toPo(request);
        Doctor existing = this.getById(doctor.getDId());
        boolean updated = this.updateById(doctor);
        if (updated) {
            String oldSection = existing == null ? null : existing.getDSection();
            String newSection = StringUtils.isNotBlank(doctor.getDSection())
                    ? doctor.getDSection()
                    : oldSection;
            cacheEvictService.evictDoctorRelated(oldSection, newSection);
        }
        return updated;
    }

    @Override
    public List<String> findAllSections() {
        return hospitalCacheService.getOrLoadList(
                CacheKeyConstants.sectionList(),
                String.class,
                doctorUserMapper::selectDistinctSections,
                CacheTtlConstants.SECTION_LIST
        );
    }

    @Override
    public DoctorListVo findDoctorBySection(String dSection) {
        return hospitalCacheService.getOrLoad(
                CacheKeyConstants.doctorBySection(dSection),
                DoctorListVo.class,
                () -> loadDoctorBySection(dSection),
                CacheTtlConstants.DOCTOR_SECTION
        );
    }

    private DoctorListVo loadDoctorBySection(String dSection) {
        List<Doctor> doctors = lambdaQuery()
                .eq(Doctor::getDSection, dSection)
                .eq(Doctor::getDState, 1)
                .list();
        DoctorListVo doctorListVo = new DoctorListVo();
        doctorListVo.setDoctors(doctorConvert.toVoList(doctors));
        return doctorListVo;
    }

    @Override
    public DoctorPageVo findDoctorBySectionPage(
            Integer pageNum, Integer pageSize, String dName, String arrangeDate, String dSection
    ) {
        Page<Doctor> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Doctor> lambdaQuery = Wrappers.<Doctor>lambdaQuery()
                .like(Doctor::getDName, dName)
                .eq(Doctor::getDSection, dSection)
                .orderByDesc(Doctor::getDState);

        IPage<Doctor> iPage = this.page(page, lambdaQuery);

        List<Doctor> records = iPage.getRecords();
        for (Doctor doctor : records) {
            LambdaQueryWrapper<Arrange> arrangeQuery = Wrappers.<Arrange>lambdaQuery()
                    .eq(Arrange::getArTime, arrangeDate)
                    .eq(Arrange::getDId, doctor.getDId());

            Arrange arrange = arrangeMapper.selectOne(arrangeQuery);

            if (arrange != null) {
                doctor.setArrangeId(arrange.getArId());
            }
        }

        DoctorPageVo pageVo = new DoctorPageVo();
        pageVo.populatePage(iPage, doctorConvert.toVoList(records));

        return pageVo;
    }

    @Override
    public Boolean updateStar(Integer dId, Double dStar) {
        Doctor doctor = this.getById(dId);
        Boolean updated = doctorUserMapper.updateStar(dId, dStar);
        if (BooleanUtils.isTrue(updated) && doctor != null) {
            cacheEvictService.evictDoctorBySection(doctor.getDSection());
        }
        return updated;
    }

    private String generateToken(Doctor doctor) {
        Map<String, String> doctorMap = Maps.newHashMap();
        doctorMap.put("dId", String.valueOf(doctor.getDId()));
        doctorMap.put("dName", doctor.getDName());
        return JwtUtil.generateToken(doctorMap);
    }

    @Override
    @Transactional
    public Boolean updatePassword(Integer dId, String dPassword) {
        try {
            int affectedRows = doctorUserMapper.updatePassword(dId, dPassword);
            return affectedRows > 0;
        } catch (Exception e) {
            log.error("更新密码SQL执行失败", e);
            return false;
        }
    }

    @Override
    public Boolean updatePasswordWithVerify(UpdatePasswordRequest request) {
        if (request == null || request.getId() == null) {
            return false;
        }

        Integer dId = request.getId();
        String oldPassword = request.getOldPassword();
        String newPassword = request.getNewPassword();

        if (StringUtils.isBlank(newPassword) || newPassword.length() < 6) {
            return false;
        }

        Doctor doctor = this.getById(dId);
        if (doctor == null) {
            return false;
        }

        String oldPasswordMd5 = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!doctor.getDPassword().equals(oldPasswordMd5)) {
            return false;
        }

        String newPasswordMd5 = DigestUtils.md5DigestAsHex(newPassword.getBytes());
        return updatePassword(dId, newPasswordMd5);
    }
}
