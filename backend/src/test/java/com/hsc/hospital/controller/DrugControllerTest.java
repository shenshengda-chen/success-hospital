package com.hsc.hospital.controller;

import com.hsc.hospital.entity.dto.request.AddDrugRequest;
import com.hsc.hospital.entity.dto.request.UpdateDrugRequest;
import com.hsc.hospital.entity.vo.DrugPageVo;
import com.hsc.hospital.entity.vo.DrugVo;
import com.hsc.hospital.service.DrugService;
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
public class DrugControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DrugService drugService;

    @InjectMocks
    private DrugController drugController;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(drugController).build();
    }

    @Test
    public void testFindDrugsPage() throws Exception {
        when(drugService.findDrugsPage(1, 10, "")).thenReturn(new DrugPageVo());

        mockMvc.perform(get("/drug/findAllDrugs")
                .param("pageNumber", "1")
                .param("size", "10")
                .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testFindDrug() throws Exception {
        when(drugService.findDrug(1)).thenReturn(new DrugVo());

        mockMvc.perform(get("/drug/findDrug")
                .param("drId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testReduceDrugNumber() throws Exception {
        when(drugService.reduceDrugNumber(1, 2)).thenReturn(true);

        mockMvc.perform(get("/drug/reduceDrugNumber")
                .param("drId", "1")
                .param("usedNumber", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddDrug() throws Exception {
        when(drugService.addDrug(any(AddDrugRequest.class))).thenReturn(true);

        mockMvc.perform(post("/drug/addDrug")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testDeleteDrug() throws Exception {
        when(drugService.deleteDrug(1)).thenReturn(true);

        mockMvc.perform(post("/drug/deleteDrug")
                .param("drId", "1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testModifyDrug() throws Exception {
        when(drugService.modifyDrug(any(UpdateDrugRequest.class))).thenReturn(true);

        mockMvc.perform(post("/drug/modifyDrug")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
