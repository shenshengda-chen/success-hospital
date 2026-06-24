package com.hsc.hospital.controller;

import com.hsc.hospital.entity.dto.request.AddDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdateDoctorRequest;
import com.hsc.hospital.entity.vo.DoctorPageVo;
import com.hsc.hospital.entity.vo.DoctorVo;
import com.hsc.hospital.entity.vo.OrdersPageVo;
import com.hsc.hospital.entity.vo.PatientPageVo;
import com.hsc.hospital.entity.vo.user.AdminUserVo;
import com.hsc.hospital.service.AdminUserService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@ExtendWith(MockitoExtension.class)
public class AdminUserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminUserService adminService;

    @Mock
    private DoctorUserService doctorUserService;

    @Mock
    private PatientUserService patientUserService;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private AdminUserController adminUserController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminUserController).build();
    }

    @Test
    public void testLogin_Success() throws Exception {
        AdminUserVo vo = new AdminUserVo();
        when(adminService.login(1, "pass")).thenReturn(vo);

        mockMvc.perform(post("/admin/login")
                .param("aId", "1")
                .param("aPassword", "pass")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testLogin_Fail() throws Exception {
        when(adminService.login(1, "pass")).thenReturn(null);

        mockMvc.perform(post("/admin/login")
                .param("aId", "1")
                .param("aPassword", "pass")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testFindAllDoctors() throws Exception {
        when(doctorUserService.findDoctorPage(1, 10, "")).thenReturn(new DoctorPageVo());

        mockMvc.perform(get("/admin/findAllDoctors")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindDoctor() throws Exception {
        when(doctorUserService.findDoctor(1)).thenReturn(new DoctorVo());

        mockMvc.perform(get("/admin/findDoctor")
                .param("dId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddDoctor() throws Exception {
        when(doctorUserService.addDoctor(any(AddDoctorRequest.class))).thenReturn(true);

        mockMvc.perform(post("/admin/addDoctor")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddDoctor_Fail() throws Exception {
        when(doctorUserService.addDoctor(any(AddDoctorRequest.class))).thenReturn(false);

        mockMvc.perform(post("/admin/addDoctor")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testDeleteDoctor() throws Exception {
        when(doctorUserService.deleteDoctor(1)).thenReturn(true);

        mockMvc.perform(post("/admin/deleteDoctor")
                .param("dId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdateDoctor() throws Exception {
        when(doctorUserService.updateDoctor(any(UpdateDoctorRequest.class))).thenReturn(true);

        mockMvc.perform(post("/admin/modifyDoctor")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindAllPatients() throws Exception {
        when(patientUserService.findPatientPage(1, 10, "")).thenReturn(new PatientPageVo());

        mockMvc.perform(get("/admin/findAllPatients")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testDeletePatient() throws Exception {
        when(patientUserService.deletePatient(1)).thenReturn(true);

        mockMvc.perform(post("/admin/deletePatient")
                .param("pId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindAllOrders() throws Exception {
        when(orderService.findOrdersPages(1, 10, "")).thenReturn(new OrdersPageVo());

        mockMvc.perform(get("/admin/findAllOrders")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testDeleteOrder() throws Exception {
        when(orderService.deleteOrder(1)).thenReturn(true);

        mockMvc.perform(post("/admin/deleteOrder")
                .param("oId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
