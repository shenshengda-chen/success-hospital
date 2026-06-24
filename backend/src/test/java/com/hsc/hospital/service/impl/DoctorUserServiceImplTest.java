package com.hsc.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.entity.convert.DoctorConvert;
import com.hsc.hospital.entity.dto.request.AddDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdateDoctorRequest;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.vo.DoctorListVo;
import com.hsc.hospital.entity.vo.DoctorPageVo;
import com.hsc.hospital.entity.vo.DoctorVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.service.serviceImpl.DoctorUserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.DigestUtils;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DoctorUserServiceImplTest {

    @Mock
    private DoctorUserMapper doctorUserMapper;

    @Mock
    private ArrangeMapper arrangeMapper;

    @Mock
    private HospitalCacheService hospitalCacheService;

    @Mock
    private CacheEvictService cacheEvictService;

    @Mock
    private DoctorConvert doctorConvert;

    @InjectMocks
    @Spy
    private DoctorUserServiceImpl doctorUserService;

    @Test
    public void testLogin_Success() {
        Doctor doctor = new Doctor();
        doctor.setDId(1);
        doctor.setDPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
        doctor.setDName("TestDoc");

        doReturn(doctor).when(doctorUserService).getById(1);

        DoctorUserVo vo = doctorUserService.login(1, "123456");

        assertNotNull(vo);
        assertEquals(1, vo.getDId());
        assertEquals("TestDoc", vo.getAName());
        assertNotNull(vo.getToken());
    }

    @Test
    public void testLogin_Fail() {
        doReturn(null).when(doctorUserService).getById(1);
        DoctorUserVo vo = doctorUserService.login(1, "123");
        assertNull(vo);
    }

    @Test
    public void testFindDoctor() {
        Doctor doctor = new Doctor();
        doctor.setDId(1);
        DoctorVo doctorVo = new DoctorVo();
        doctorVo.setDId(1);

        doReturn(doctor).when(doctorUserService).getById(1);
        when(doctorConvert.toVo(doctor)).thenReturn(doctorVo);

        DoctorVo vo = doctorUserService.findDoctor(1);
        assertNotNull(vo);
        assertEquals(1, vo.getDId());
    }

    @Test
    public void testDeleteDoctor() {
        Doctor existing = new Doctor();
        existing.setDSection("Cardiology");
        
        doReturn(existing).when(doctorUserService).getById(1);
        doReturn(true).when(doctorUserService).updateById(any(Doctor.class));

        Boolean res = doctorUserService.deleteDoctor(1);
        assertTrue(res);
        verify(cacheEvictService).evictDoctorRelated("Cardiology", "Cardiology");
    }

    @Test
    public void testUpdatePassword() {
        when(doctorUserMapper.updatePassword(1, "newPass")).thenReturn(1);
        Boolean result = doctorUserService.updatePassword(1, "newPass");
        assertTrue(result);
    }

    @Test
    public void testFindAllSections() {
        List<String> mockList = Collections.singletonList("Section1");
        when(hospitalCacheService.getOrLoadList(anyString(), eq(String.class), any(), anyLong())).thenReturn(mockList);
        List<String> res = doctorUserService.findAllSections();
        assertEquals(1, res.size());
        assertEquals("Section1", res.get(0));
    }

    @Test
    public void testAddDoctor_Success() {
        AddDoctorRequest req = new AddDoctorRequest();
        Doctor doctor = new Doctor();
        doctor.setDId(1);
        doctor.setDPassword("123456");

        when(doctorConvert.toPo(req)).thenReturn(doctor);
        doReturn(null).when(doctorUserService).getById(1);
        doReturn(true).when(doctorUserService).save(any(Doctor.class));

        Boolean res = doctorUserService.addDoctor(req);
        assertTrue(res);
        assertNotNull(doctor.getDPassword());
        assertEquals(1, doctor.getDState());
    }

    @Test
    public void testFindDoctorPage() {
        IPage<Doctor> page = new Page<>();
        page.setRecords(Collections.singletonList(new Doctor()));
        
        doReturn(page).when(doctorUserService).page(any(Page.class), any(LambdaQueryWrapper.class));
        when(doctorConvert.toVoList(anyList())).thenReturn(Collections.emptyList());
        
        DoctorPageVo result = doctorUserService.findDoctorPage(1, 10, "query");
        assertNotNull(result);
    }
}
