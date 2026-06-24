package com.hsc.hospital.service.impl;

import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.HospitalCacheService;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.cache.SlotLockService;
import com.hsc.hospital.entity.convert.ArrangeConvert;
import com.hsc.hospital.entity.dto.request.AddArrangeRequest;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.vo.ArrangeVo;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.service.serviceImpl.ArrangeServiceImpl;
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
public class ArrangeServiceImplTest {

    @Mock
    private ArrangeMapper arrangeMapper;

    @Mock
    private DoctorUserMapper doctorUserMapper;

    @Mock
    private HospitalCacheService hospitalCacheService;

    @Mock
    private SlotCacheService slotCacheService;

    @Mock
    private SlotLockService slotLockService;

    @Mock
    private CacheEvictService cacheEvictService;

    @Mock
    private ArrangeConvert arrangeConvert;

    @InjectMocks
    @Spy
    private ArrangeServiceImpl arrangeService;

    @Test
    public void testFindArrange() {
        Arrange arrange = new Arrange();
        arrange.setArId("1");
        
        when(hospitalCacheService.getOrLoadList(anyString(), eq(Arrange.class), any(), anyLong()))
                .thenReturn(Collections.singletonList(arrange));
        when(slotCacheService.getSlot("1")).thenReturn(15);
        
        ArrangeVo vo = new ArrangeVo();
        when(arrangeConvert.toVoList(anyList())).thenReturn(Collections.singletonList(vo));

        List<ArrangeVo> result = arrangeService.findArrange("2026-06-24", "Cardiology");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(15, arrange.getRemainingSlots());
    }

    @Test
    public void testAddArrange() {
        AddArrangeRequest req = new AddArrangeRequest();
        Arrange arrange = new Arrange();
        arrange.setArId("1");
        arrange.setArTime("2026-06-24");
        arrange.setRemainingSlots(10);
        arrange.setDId(1);
        
        when(arrangeConvert.toPo(req)).thenReturn(arrange);
        doReturn(null).when(arrangeService).getById("1");
        doReturn(true).when(arrangeService).save(arrange);
        
        Doctor doc = new Doctor();
        doc.setDSection("Cardiology");
        when(doctorUserMapper.selectById(1)).thenReturn(doc);

        Boolean res = arrangeService.addArrange(req);
        assertTrue(res);
        verify(slotCacheService).initSlotWithTtl(eq("1"), eq(10), anyLong());
        verify(cacheEvictService).evictArrange("2026-06-24", "Cardiology");
    }

    @Test
    public void testDeleteArrange() {
        Arrange arrange = new Arrange();
        arrange.setArId("1");
        arrange.setArTime("2026-06-24");
        arrange.setDId(1);
        
        doReturn(arrange).when(arrangeService).getById("1");
        doReturn(true).when(arrangeService).removeById("1");
        
        Doctor doc = new Doctor();
        doc.setDSection("Cardiology");
        when(doctorUserMapper.selectById(1)).thenReturn(doc);

        Boolean res = arrangeService.deleteArrange("1");
        assertTrue(res);
        verify(slotCacheService).deleteSlot("1");
        verify(slotLockService).deleteLock("1");
        verify(cacheEvictService).evictArrange("2026-06-24", "Cardiology");
    }
}
