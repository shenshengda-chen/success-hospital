package com.hsc.hospital.controller;

import com.hsc.hospital.entity.dto.request.AddCheckRequest;
import com.hsc.hospital.entity.dto.request.UpdateCheckRequest;
import com.hsc.hospital.entity.vo.CheckVo;
import com.hsc.hospital.entity.vo.ChecksPageVo;
import com.hsc.hospital.service.CheckService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class CheckControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CheckService checkService;

    @InjectMocks
    private CheckController checkController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(checkController).build();
    }

    @Test
    public void testFindAllChecks() throws Exception {
        when(checkService.findChecksPage(1, 10, "")).thenReturn(new ChecksPageVo());

        mockMvc.perform(get("/check/findAllChecks")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindCheck() throws Exception {
        when(checkService.findCheck(1)).thenReturn(new CheckVo());

        mockMvc.perform(get("/check/findCheck")
                .param("chId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddCheck() throws Exception {
        when(checkService.addCheck(any(AddCheckRequest.class))).thenReturn(true);

        mockMvc.perform(post("/check/addCheck")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdateCheck() throws Exception {
        when(checkService.updateChecks(any(UpdateCheckRequest.class))).thenReturn(true);

        mockMvc.perform(post("/check/modifyCheck")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testDeleteCheck() throws Exception {
        when(checkService.deleteChecks(1)).thenReturn(true);

        mockMvc.perform(post("/check/deleteCheck")
                .param("chId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
