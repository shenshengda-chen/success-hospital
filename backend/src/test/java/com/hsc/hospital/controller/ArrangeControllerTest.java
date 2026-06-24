package com.hsc.hospital.controller;

import com.hsc.hospital.entity.dto.request.AddArrangeRequest;
import com.hsc.hospital.service.ArrangeService;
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
public class ArrangeControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ArrangeService arrangeService;

    @InjectMocks
    private ArrangeController arrangeController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(arrangeController).build();
    }

    @Test
    public void testFindArrange() throws Exception {
        when(arrangeService.findArrange("2026-06-24", "Cardiology")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/arrange/findByTime")
                .param("arTime", "2026-06-24")
                .param("dSection", "Cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddArrange_Success() throws Exception {
        when(arrangeService.addArrange(any(AddArrangeRequest.class))).thenReturn(true);

        mockMvc.perform(post("/arrange/addArrange")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testDeleteArrange_Success() throws Exception {
        when(arrangeService.deleteArrange("1")).thenReturn(true);

        mockMvc.perform(post("/arrange/deleteArrange")
                .param("arId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
