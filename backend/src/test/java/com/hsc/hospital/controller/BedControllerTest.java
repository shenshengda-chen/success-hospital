package com.hsc.hospital.controller;

import com.hsc.hospital.entity.dto.request.AddBedRequest;
import com.hsc.hospital.entity.dto.request.UpdateBedRequest;
import com.hsc.hospital.entity.vo.BedPageVo;
import com.hsc.hospital.service.BedService;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class BedControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BedService bedService;

    @InjectMocks
    private BedController bedController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(bedController).build();
    }

    @Test
    public void testFindEmptyBed() throws Exception {
        when(bedService.findEmptyBed()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/bed/findNullBed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindBedByPid() throws Exception {
        when(bedService.findBedByPid(1)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/bed/findBedByPid")
                .param("pId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindAllBeds() throws Exception {
        when(bedService.findAllBeds(1, 10, "")).thenReturn(new BedPageVo());

        mockMvc.perform(get("/bed/findAllBeds")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindBed() throws Exception {
        mockMvc.perform(get("/bed/findBed")
                .param("bId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddBed_Success() throws Exception {
        when(bedService.addBed(any(AddBedRequest.class))).thenReturn(true);

        mockMvc.perform(post("/bed/addBed")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testUpdateBed_Success() throws Exception {
        when(bedService.updateBed(any(UpdateBedRequest.class))).thenReturn(true);

        mockMvc.perform(post("/bed/updateBed")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testDeleteBed_Success() throws Exception {
        when(bedService.deleteBed(1)).thenReturn(true);

        mockMvc.perform(post("/bed/deleteBed")
                .param("bId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testEmptyBed() throws Exception {
        when(bedService.clearBed(1)).thenReturn(true);

        mockMvc.perform(post("/bed/emptyBed")
                .param("bId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testCountBed() throws Exception {
        when(bedService.countBed(anyString())).thenReturn(5);

        mockMvc.perform(get("/bed/bedPeople"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
