package com.hsc.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsc.hospital.entity.dto.request.AddOrderRequest;
import com.hsc.hospital.entity.dto.request.AddPatientRequest;
import com.hsc.hospital.entity.dto.request.UpdatePasswordRequest;
import com.hsc.hospital.entity.dto.request.UpdatePatientRequest;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.vo.DoctorListVo;
import com.hsc.hospital.entity.vo.user.PatientUserVo;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class PatientUserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DoctorUserService doctorUserService;

    @Mock
    private PatientUserService patientUserService;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private PatientUserController patientUserController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(patientUserController).build();
    }

    @Test
    public void testLogin() throws Exception {
        when(patientUserService.login(1, "pass")).thenReturn(new PatientUserVo());

        mockMvc.perform(post("/patient/login")
                .param("pId", "1")
                .param("pPassword", "pass")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindDoctorBySection() throws Exception {
        when(doctorUserService.findDoctorBySection("Cardiology")).thenReturn(new DoctorListVo());

        mockMvc.perform(get("/patient/findDoctorBySection")
                .param("dSection", "Cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindAllSections() throws Exception {
        when(doctorUserService.findAllSections()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/patient/findAllSections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddOrder() throws Exception {
        mockMvc.perform(get("/patient/addOrder")
                .param("arId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindOrderByPid() throws Exception {
        when(orderService.findOrderByPid(1)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/patient/findOrderByPid")
                .param("pId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddPatient() throws Exception {
        when(patientUserService.addPatient(any(AddPatientRequest.class))).thenReturn(true);

        mockMvc.perform(get("/patient/addPatient"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testExportPDF() throws Exception {
        Orders order = new Orders();
        order.setOId(1);
        order.setDId(1);
        order.setPId(1);
        order.setOEnd("2026-06-24");
        order.setORecord("record");
        order.setOCheck("check");
        order.setODrug("drug");
        order.setOAdvice("advice");
        com.hsc.hospital.entity.po.Patient patient = new com.hsc.hospital.entity.po.Patient();
        patient.setPName("Test");
        patient.setPGender("M");
        patient.setPAge(20);
        patient.setPPhone("123");
        order.setPatient(patient);
        when(orderService.findOrderByOid(1)).thenReturn(order);

        // PdfUtil is static, but we can test the endpoint
        mockMvc.perform(get("/patient/pdf")
                .param("oId", "1"))
                .andExpect(status().isOk());
    }

    @Test
    public void testPatientAge() throws Exception {
        when(patientUserService.patientAge()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/patient/patientAge"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdatePatientInfo() throws Exception {
        UpdatePatientRequest req = new UpdatePatientRequest();
        when(patientUserService.updatePatient(any(UpdatePatientRequest.class))).thenReturn(true);

        mockMvc.perform(post("/patient/updatePatientInfo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdatePassword() throws Exception {
        UpdatePasswordRequest req = new UpdatePasswordRequest();
        when(patientUserService.updatePasswordWithVerify(any(UpdatePasswordRequest.class))).thenReturn(true);

        mockMvc.perform(post("/patient/updatePassword")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
