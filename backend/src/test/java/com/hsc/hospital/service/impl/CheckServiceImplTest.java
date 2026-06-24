package com.hsc.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsc.hospital.entity.convert.CheckConvert;
import com.hsc.hospital.entity.dto.request.AddCheckRequest;
import com.hsc.hospital.entity.dto.request.UpdateCheckRequest;
import com.hsc.hospital.entity.po.Checks;
import com.hsc.hospital.entity.vo.CheckVo;
import com.hsc.hospital.entity.vo.ChecksPageVo;
import com.hsc.hospital.mapper.CheckMapper;
import com.hsc.hospital.service.serviceImpl.CheckServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CheckServiceImplTest {

    @Mock
    private CheckMapper checkMapper;

    @Mock
    private CheckConvert checkConvert;

    @InjectMocks
    @Spy
    private CheckServiceImpl checkService;

    @Test
    public void testFindCheck() {
        Checks checks = new Checks();
        checks.setChId(1);
        CheckVo vo = new CheckVo();
        
        doReturn(checks).when(checkService).getById(1);
        when(checkConvert.toVo(checks)).thenReturn(vo);
        
        CheckVo result = checkService.findCheck(1);
        assertNotNull(result);
    }

    @Test
    public void testAddCheck() {
        AddCheckRequest req = new AddCheckRequest();
        Checks checks = new Checks();
        checks.setChId(1);
        
        when(checkConvert.toPo(req)).thenReturn(checks);
        doReturn(null).when(checkService).getById(1);
        doReturn(true).when(checkService).save(checks);
        
        Boolean res = checkService.addCheck(req);
        assertTrue(res);
    }

    @Test
    public void testDeleteChecks() {
        doReturn(true).when(checkService).removeById(1);
        Boolean res = checkService.deleteChecks(1);
        assertTrue(res);
    }

    @Test
    public void testUpdateChecks() {
        UpdateCheckRequest req = new UpdateCheckRequest();
        Checks checks = new Checks();
        when(checkConvert.toPo(req)).thenReturn(checks);
        doReturn(true).when(checkService).updateById(checks);
        
        Boolean res = checkService.updateChecks(req);
        assertTrue(res);
    }
}
