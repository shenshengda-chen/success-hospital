package com.hsc.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsc.hospital.entity.dto.request.AddAnnouncementRequest;
import com.hsc.hospital.entity.vo.AnnouncementListVo;
import com.hsc.hospital.service.AnnouncementService;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AnnouncementControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AnnouncementService announcementService;

    @InjectMocks
    private AnnouncementController announcementController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(announcementController).build();
    }

    @Test
    public void testGetAnnouncementList() throws Exception {
        when(announcementService.getAnnouncementList("doctor")).thenReturn(new AnnouncementListVo());

        mockMvc.perform(get("/announcement/list")
                .param("targetType", "doctor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddAnnouncement_Success() throws Exception {
        AddAnnouncementRequest req = new AddAnnouncementRequest();
        when(announcementService.addAnnouncement(any(AddAnnouncementRequest.class))).thenReturn(true);

        mockMvc.perform(post("/announcement/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    public void testAddAnnouncement_Fail() throws Exception {
        AddAnnouncementRequest req = new AddAnnouncementRequest();
        when(announcementService.addAnnouncement(any(AddAnnouncementRequest.class))).thenReturn(false);

        mockMvc.perform(post("/announcement/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testDeleteAnnouncement() throws Exception {
        when(announcementService.deleteAnnouncement(1)).thenReturn(true);

        mockMvc.perform(delete("/announcement/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }
}
