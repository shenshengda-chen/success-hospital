package com.hsc.hospital.controller;

import com.hsc.hospital.entity.vo.user.AdminUserVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;
import com.hsc.hospital.entity.vo.user.PatientUserVo;
import com.hsc.hospital.service.AdminUserService;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.service.PatientUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminUserService adminUserService;

    @Mock
    private DoctorUserService doctorUserService;

    @Mock
    private PatientUserService patientUserService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    @Test
    public void testLogin_Admin() throws Exception {
        AdminUserVo admin = new AdminUserVo();
        admin.setAId(1);
        admin.setAName("admin");
        
        when(adminUserService.login(1, "pass")).thenReturn(admin);
        when(doctorUserService.login(1, "pass")).thenReturn(null);
        when(patientUserService.login(1, "pass")).thenReturn(null);

        mockMvc.perform(post("/auth/login")
                .param("id", "1")
                .param("password", "pass")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.defaultRole").value("管理员"));
    }

    @Test
    public void testLogin_Patient() throws Exception {
        PatientUserVo patient = new PatientUserVo();
        patient.setPId(1);
        patient.setPName("patient");
        
        when(adminUserService.login(1, "pass")).thenReturn(null);
        when(doctorUserService.login(1, "pass")).thenReturn(null);
        when(patientUserService.login(1, "pass")).thenReturn(patient);

        mockMvc.perform(post("/auth/login")
                .param("id", "1")
                .param("password", "pass")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.defaultRole").value("患者"));
    }

    @Test
    public void testLogin_Fail() throws Exception {
        when(adminUserService.login(1, "pass")).thenReturn(null);
        when(doctorUserService.login(1, "pass")).thenReturn(null);
        when(patientUserService.login(1, "pass")).thenReturn(null);

        mockMvc.perform(post("/auth/login")
                .param("id", "1")
                .param("password", "pass")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(400));
    }
}
