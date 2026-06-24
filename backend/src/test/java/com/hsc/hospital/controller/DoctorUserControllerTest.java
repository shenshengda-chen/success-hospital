package com.hsc.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsc.hospital.entity.dto.request.UpdateDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdatePasswordRequest;
import com.hsc.hospital.entity.vo.DoctorPageVo;
import com.hsc.hospital.entity.vo.PatientVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;
import com.hsc.hospital.service.DoctorUserService;
import com.hsc.hospital.service.OrderService;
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

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class DoctorUserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DoctorUserService doctorUserService;

    @Mock
    private OrderService orderService;

    @Mock
    private PatientUserService patientUserService;

    @InjectMocks
    private DoctorUserController doctorUserController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(doctorUserController).build();
    }

    @Test
    public void testLogin_Success() throws Exception {
        when(doctorUserService.login(1, "pass")).thenReturn(new DoctorUserVo());

        mockMvc.perform(post("/doctor/login")
                .param("dId", "1")
                .param("dPassword", "pass")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindOrderByNull() throws Exception {
        when(orderService.findOrderByNull(1, "2026-06-24")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/doctor/findOrderByNull")
                .param("dId", "1")
                .param("oStart", "2026-06-24"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindPatientById() throws Exception {
        when(patientUserService.findPatientById(1)).thenReturn(new PatientVo());

        mockMvc.perform(get("/doctor/findPatientById")
                .param("pId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindDoctorBySectionPage() throws Exception {
        when(doctorUserService.findDoctorBySectionPage(1, 10, "", "", "Cardiology")).thenReturn(new DoctorPageVo());

        mockMvc.perform(get("/doctor/findDoctorBySectionPage")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", "")
                .param("arrangeDate", "")
                .param("dSection", "Cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdateStar() throws Exception {
        when(doctorUserService.updateStar(1, 5.0)).thenReturn(true);

        mockMvc.perform(get("/doctor/updateStar")
                .param("dId", "1")
                .param("dStar", "5.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdateDoctorInfo() throws Exception {
        UpdateDoctorRequest req = new UpdateDoctorRequest();
        when(doctorUserService.updateDoctor(any(UpdateDoctorRequest.class))).thenReturn(true);

        mockMvc.perform(post("/doctor/updateDoctorInfo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdatePassword() throws Exception {
        UpdatePasswordRequest req = new UpdatePasswordRequest();
        when(doctorUserService.updatePasswordWithVerify(any(UpdatePasswordRequest.class))).thenReturn(true);

        mockMvc.perform(post("/doctor/updatePassword")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
