package com.hsc.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsc.hospital.entity.convert.DrugConvert;
import com.hsc.hospital.entity.dto.request.AddDrugRequest;
import com.hsc.hospital.entity.dto.request.UpdateDrugRequest;
import com.hsc.hospital.entity.po.Drug;
import com.hsc.hospital.entity.vo.DrugPageVo;
import com.hsc.hospital.entity.vo.DrugVo;
import com.hsc.hospital.mapper.DrugMapper;
import com.hsc.hospital.service.serviceImpl.DrugServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DrugServiceImplTest {

    @Mock
    private DrugMapper drugMapper;

    @Mock
    private DrugConvert drugConvert;

    @InjectMocks
    @Spy
    private DrugServiceImpl drugService;

    @Test
    public void testFindDrug() {
        Drug drug = new Drug();
        drug.setDrId(1);
        DrugVo vo = new DrugVo();
        when(drugConvert.toVo(drug)).thenReturn(vo);
        doReturn(drug).when(drugService).getById(1);

        DrugVo result = drugService.findDrug(1);
        assertNotNull(result);
    }

    @Test
    public void testReduceDrugNumber_Success() {
        Drug drug = new Drug();
        drug.setDrId(1);
        drug.setDrNumber(10);
        
        doReturn(drug).when(drugService).getById(1);
        doReturn(true).when(drugService).updateById(drug);
        
        Boolean res = drugService.reduceDrugNumber(1, 5);
        assertTrue(res);
        assertEquals(5, drug.getDrNumber());
    }

    @Test
    public void testReduceDrugNumber_Fail() {
        Drug drug = new Drug();
        drug.setDrId(1);
        drug.setDrNumber(2);
        
        doReturn(drug).when(drugService).getById(1);
        
        Boolean res = drugService.reduceDrugNumber(1, 5);
        assertFalse(res);
    }

    @Test
    public void testAddDrug() {
        AddDrugRequest req = new AddDrugRequest();
        Drug drug = new Drug();
        drug.setDrId(1);
        
        when(drugConvert.toPo(req)).thenReturn(drug);
        doReturn(null).when(drugService).getById(1);
        doReturn(true).when(drugService).save(drug);
        
        Boolean res = drugService.addDrug(req);
        assertTrue(res);
    }

    @Test
    public void testDeleteDrug() {
        doReturn(true).when(drugService).removeById(1);
        Boolean res = drugService.deleteDrug(1);
        assertTrue(res);
    }

    @Test
    public void testModifyDrug() {
        UpdateDrugRequest req = new UpdateDrugRequest();
        Drug drug = new Drug();
        when(drugConvert.toPo(req)).thenReturn(drug);
        doReturn(true).when(drugService).updateById(drug);
        
        Boolean res = drugService.modifyDrug(req);
        assertTrue(res);
    }
}
