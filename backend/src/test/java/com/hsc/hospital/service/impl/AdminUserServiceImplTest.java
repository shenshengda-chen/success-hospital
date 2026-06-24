package com.hsc.hospital.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import com.hsc.hospital.entity.po.Admin;
import com.hsc.hospital.entity.vo.user.AdminUserVo;
import com.hsc.hospital.mapper.AdminUserMapper;
import com.hsc.hospital.service.serviceImpl.AdminUserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AdminUserServiceImplTest {

  @Mock private AdminUserMapper adminUserMapper;

  @InjectMocks private AdminUserServiceImpl adminUserService;

  @Test
  public void testLoginSuccess() {
    Admin admin = new Admin();
    admin.setAId(1001);
    admin.setAPassword("123456");
    admin.setAName("AdminTest");

    when(adminUserMapper.selectById(1001)).thenReturn(admin);

    AdminUserVo vo = adminUserService.login(1001, "123456");

    assertNotNull(vo);
    assertEquals(1001, vo.getAId());
    assertEquals("AdminTest", vo.getAName());
    assertNotNull(vo.getToken());
  }

  @Test
  public void testLoginNotFound() {
    when(adminUserMapper.selectById(anyInt())).thenReturn(null);
    AdminUserVo vo = adminUserService.login(1002, "123456");
    assertNull(vo);
  }

  @Test
  public void testLoginWrongPassword() {
    Admin admin = new Admin();
    admin.setAId(1001);
    admin.setAPassword("123456");
    admin.setAName("AdminTest");

    when(adminUserMapper.selectById(1001)).thenReturn(admin);

    AdminUserVo vo = adminUserService.login(1001, "wrongpass");
    assertNull(vo);
  }
}

