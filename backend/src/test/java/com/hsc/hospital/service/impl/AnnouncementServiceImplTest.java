package com.hsc.hospital.service.impl;

import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.entity.convert.AnnouncementConvert;
import com.hsc.hospital.entity.dto.request.AddAnnouncementRequest;
import com.hsc.hospital.entity.po.Announcement;
import com.hsc.hospital.entity.vo.AnnouncementListVo;
import com.hsc.hospital.mapper.AnnouncementMapper;
import com.hsc.hospital.service.serviceImpl.AnnouncementServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AnnouncementServiceImplTest {

    @Mock
    private AnnouncementMapper announcementMapper;

    @Mock
    private HospitalCacheService hospitalCacheService;

    @Mock
    private CacheEvictService cacheEvictService;

    @Mock
    private AnnouncementConvert announcementConvert;

    @InjectMocks
    @Spy
    private AnnouncementServiceImpl announcementService;

    @Test
    public void testGetAnnouncementList() {
        Announcement announcement = new Announcement();
        announcement.setId(1);
        
        when(hospitalCacheService.getOrLoadList(anyString(), eq(Announcement.class), any(), anyLong()))
                .thenReturn(Collections.singletonList(announcement));
                
        AnnouncementListVo listVo = new AnnouncementListVo();
        when(announcementConvert.toListVo(anyList())).thenReturn(listVo);
        
        AnnouncementListVo result = announcementService.getAnnouncementList("doctor");
        assertNotNull(result);
    }

    @Test
    public void testAddAnnouncement() {
        AddAnnouncementRequest req = new AddAnnouncementRequest();
        Announcement announcement = new Announcement();
        
        when(announcementConvert.toPo(req)).thenReturn(announcement);
        doReturn(true).when(announcementService).save(announcement);
        
        boolean res = announcementService.addAnnouncement(req);
        assertTrue(res);
        verify(cacheEvictService).evictAllNoticeLists();
        assertEquals(1, announcement.getStatus());
        assertNotNull(announcement.getPublishTime());
    }

    @Test
    public void testDeleteAnnouncement() {
        doReturn(true).when(announcementService).updateById(any(Announcement.class));
        
        boolean res = announcementService.deleteAnnouncement(1);
        assertTrue(res);
        verify(cacheEvictService).evictAllNoticeLists();
    }
}
