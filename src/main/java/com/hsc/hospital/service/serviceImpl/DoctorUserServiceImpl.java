package com.hsc.hospital.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.vo.DoctorListVo;
import com.hsc.hospital.entity.vo.DoctorPageVo;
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

import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.CacheKeyConstants;
import com.hsc.hospital.cache.CacheTtlConstants;
import com.hsc.hospital.cache.HospitalCacheService;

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
    @Override
    public DoctorUserVo login(Integer dId, String dPassword) {
        //通过医生id（账号）查询医生
        Doctor doctor = this.getById(dId);
        //查询不到账号记录
        if (doctor == null) {
            return null;
        }
        //密码错误
        if (BooleanUtils.isFalse(
                doctor.getDPassword().equals(DigestUtils.md5DigestAsHex(dPassword.getBytes()))
        )) {
            return null;
        }
        //组装接口数据结果
        DoctorUserVo vo = new DoctorUserVo();
        vo.setDId(doctor.getDId());
        vo.setAName(doctor.getDName());
        vo.setToken(generateToken(doctor));
        return vo;
    }
    @Override
    public DoctorPageVo findDoctorPage(Integer pageNum, Integer pageSize, String query) {
        //分页条件
        Page<Doctor> page = new Page<>(pageNum, pageSize);
        //查询条件
        LambdaQueryWrapper<Doctor> lambadaQuery = Wrappers.<Doctor>lambdaQuery()
                //模糊匹配 姓名
                .like(Doctor::getDName, query)
                //是否在职倒序（优先展示在职的）
                .orderByDesc(Doctor::getDState);

        //分页查询
        IPage<Doctor> iPage = this.page(page, lambadaQuery);
        //组装分页返回对象
        DoctorPageVo doctorVo = new DoctorPageVo();
        doctorVo.populatePage(iPage);
        return doctorVo;
    }

    @Override
    public Doctor findDoctor(Integer dId) {
        return this.getById(dId);
    }
    @Override
    public Boolean addDoctor(Doctor doctor) {
        //通过 dId（医生账号）查询数据库是否存在记录
        Doctor existDoctor = lambdaQuery()
                //dId 相等的医生数据
                .eq(Doctor::getDId, doctor.getDId())
                .one();
        //新增的医生账号已经存在
        if (BooleanUtils.isFalse(existDoctor == null)) {
            return Boolean.FALSE;
        }
        //密码加密
        String password = DigestUtils.md5DigestAsHex(doctor.getDPassword().getBytes());
        //设置医生数据
        doctor.setDPassword(password);
        doctor.setDState(1);
        doctor.setDStar(0.00);
        doctor.setDPeople(0);
        //保存
        boolean saved = this.save(doctor);
        if (saved) {
            cacheEvictService.evictDoctorRelated(null, doctor.getDSection());
        }
        return saved;
    }
    @Override
    public Boolean deleteDoctor(int dId) {
        Doctor existing = this.getById(dId);
        //更新为不在职状态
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
    public Boolean updateDoctor(Doctor doctor) {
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

     // @param dSection 科室 @return 医生列表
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
        doctorListVo.setDoctors(doctors);
        return doctorListVo;
    }

    /**
     * 通过科室查询所有医生信息 - 分页
     *
     * @param pageNum     分页页面
     * @param pageSize    分页大小
     * @param dName       查询条件（医生名字）
     * @param arrangeDate 排班时间
     * @param dSection    科室
     * @return 医生信息
     */
    @Override
    public DoctorPageVo findDoctorBySectionPage(
            Integer pageNum, Integer pageSize, String dName, String arrangeDate, String dSection
    ) {
        //分页条件
        Page<Doctor> page = new Page<>(pageNum, pageSize);

        //查询条件
        LambdaQueryWrapper<Doctor> lambdaQuery = Wrappers.<Doctor>lambdaQuery()
                //模糊匹配医生名字
                .like(Doctor::getDName, dName)
                //科室
                .eq(Doctor::getDSection, dSection)
                //按在职状态排序
                .orderByDesc(Doctor::getDState);

        //分页查询
        IPage<Doctor> iPage = this.page(page, lambdaQuery);

        //组装分页结果
        DoctorPageVo pageVo = new DoctorPageVo();
        pageVo.populatePage(iPage);

        //查询医生是否已排班
        List<Doctor> records = iPage.getRecords();
        for (Doctor doctor : records) {
            //查询条件
            LambdaQueryWrapper<Arrange> arrangeQuery = Wrappers.<Arrange>lambdaQuery()
                    //排班时间
                    .eq(Arrange::getArTime, arrangeDate)
                    //医生id
                    .eq(Arrange::getDId, doctor.getDId());

            //查询医生排班
            Arrange arrange = arrangeMapper.selectOne(arrangeQuery);

            if (arrange != null) {
                //设置医生的排班信息
                doctor.setArrangeId(arrange.getArId());
            }
        }

        return pageVo;
    }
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

    // DoctorUserServiceImpl.java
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


}
