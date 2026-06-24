package com.hsc.hospital.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsc.hospital.entity.convert.PatientConvert;
import com.hsc.hospital.entity.dto.request.AddPatientRequest;
import com.hsc.hospital.entity.po.Patient;
import com.hsc.hospital.entity.vo.PatientPageVo;
import com.hsc.hospital.entity.vo.user.PatientUserVo;
import com.hsc.hospital.mapper.PatientUserMapper;
import com.hsc.hospital.service.serviceImpl.PatientUserServiceImpl;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.DigestUtils;

@ExtendWith(MockitoExtension.class)
public class PatientUserServiceImplTest {

  @Mock private PatientUserMapper patientMapper;

  @Mock private PatientConvert patientConvert;

  @InjectMocks @Spy private PatientUserServiceImpl patientUserService;

  @Test
  public void testLoginSuccess() {
    Patient patient = new Patient();
    patient.setPId(1);
    patient.setPPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
    patient.setPName("TestPatient");

    doReturn(patient).when(patientUserService).getById(1);

    PatientUserVo vo = patientUserService.login(1, "123456");

    assertNotNull(vo);
    assertEquals(1, vo.getPId());
    assertEquals("TestPatient", vo.getPName());
    assertNotNull(vo.getToken());
  }

  @Test
  public void testLoginFailNotFound() {
    doReturn(null).when(patientUserService).getById(1);
    PatientUserVo vo = patientUserService.login(1, "123456");
    assertNull(vo);
  }

  @Test
  public void testDeletePatient() {
    doReturn(true).when(patientUserService).updateById(any(Patient.class));
    Boolean result = patientUserService.deletePatient(1);
    assertTrue(result);
  }

  @Test
  public void testPatientAge() {
    when(patientMapper.patientAge(anyInt(), anyInt())).thenReturn(5);
    List<Integer> ages = patientUserService.patientAge();
    assertNotNull(ages);
    assertEquals(10, ages.size());
    assertEquals(5, ages.get(0));
  }

  @Test
  public void testUpdatePasswordSuccess() {
    when(patientMapper.updatePassword(1, "newPass")).thenReturn(1);
    Boolean result = patientUserService.updatePassword(1, "newPass");
    assertTrue(result);
  }

  @Test
  public void testAddPatientSuccess() {
    AddPatientRequest req = new AddPatientRequest();
    Patient patient = new Patient();
    patient.setPId(1);
    patient.setPBirthday("2000-01-01");
    patient.setPPassword("123456");

    when(patientConvert.toPo(req)).thenReturn(patient);
    doReturn(null).when(patientUserService).getById(1);
    doReturn(true).when(patientUserService).save(any(Patient.class));

    Boolean res = patientUserService.addPatient(req);
    assertTrue(res);
    assertNotNull(patient.getPPassword());
    assertEquals(1, patient.getPState());
  }

  @Test
  public void testFindPatientPage() {
    IPage<Patient> page = new Page<>();
    page.setRecords(Collections.singletonList(new Patient()));

    doReturn(page).when(patientUserService).page(any(Page.class), any(LambdaQueryWrapper.class));

    PatientPageVo vo = new PatientPageVo();
    when(patientConvert.toVoList(anyList())).thenReturn(Collections.emptyList());

    PatientPageVo result = patientUserService.findPatientPage(1, 10, "query");
    assertNotNull(result);
  }
}

