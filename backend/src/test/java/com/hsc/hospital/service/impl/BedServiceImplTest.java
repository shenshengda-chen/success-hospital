package com.hsc.hospital.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.hsc.hospital.entity.convert.BedConvert;
import com.hsc.hospital.entity.dto.request.AddBedRequest;
import com.hsc.hospital.entity.dto.request.UpdateBedRequest;
import com.hsc.hospital.entity.po.Bed;
import com.hsc.hospital.entity.vo.BedVo;
import com.hsc.hospital.mapper.BedMapper;
import com.hsc.hospital.service.serviceImpl.BedServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class BedServiceImplTest {

  @Mock private BedMapper bedMapper;

  @Mock private BedConvert bedConvert;

  @InjectMocks @Spy private BedServiceImpl bedService;

  @Test
  public void testFindBed() {
    Bed bed = new Bed();
    bed.setBId(1);
    BedVo vo = new BedVo();
    when(bedConvert.toVo(bed)).thenReturn(vo);
    doReturn(bed).when(bedService).getById(1);

    BedVo result = bedService.findBed(1);
    assertNotNull(result);
  }

  @Test
  public void testAddBedSuccess() {
    AddBedRequest req = new AddBedRequest();
    Bed bed = new Bed();
    bed.setBId(1);

    when(bedConvert.toPo(req)).thenReturn(bed);
    doReturn(null).when(bedService).getById(1);
    doReturn(true).when(bedService).save(bed);

    Boolean result = bedService.addBed(req);
    assertTrue(result);
    assertEquals(0, bed.getBState());
  }

  @Test
  public void testAddBedFailExists() {
    AddBedRequest req = new AddBedRequest();
    Bed bed = new Bed();
    bed.setBId(1);

    when(bedConvert.toPo(req)).thenReturn(bed);
    doReturn(new Bed()).when(bedService).getById(1);

    Boolean result = bedService.addBed(req);
    assertFalse(result);
  }

  @Test
  public void testUpdateBedSuccess() {
    UpdateBedRequest req = new UpdateBedRequest();
    Bed bed = new Bed();
    bed.setBId(1);
    bed.setBState(0);

    Bed existBed = new Bed();
    existBed.setBId(1);
    existBed.setBState(0);
    existBed.setVersion(1);

    when(bedConvert.toPo(req)).thenReturn(bed);
    doReturn(existBed).when(bedService).getById(1);
    doReturn(true).when(bedService).updateById(bed);

    Boolean result = bedService.updateBed(req);
    assertTrue(result);
    assertEquals(1, bed.getBState());
    assertEquals(1, bed.getVersion());
    assertNotNull(bed.getBStart());
  }

  @Test
  public void testUpdateBedFailOccupied() {
    UpdateBedRequest req = new UpdateBedRequest();
    Bed bed = new Bed();
    bed.setBId(1);

    Bed existBed = new Bed();
    existBed.setBId(1);
    existBed.setBState(1);

    when(bedConvert.toPo(req)).thenReturn(bed);
    doReturn(existBed).when(bedService).getById(1);

    Boolean result = bedService.updateBed(req);
    assertFalse(result);
  }

  @Test
  public void testDeleteBed() {
    doReturn(true).when(bedService).removeById(1);
    Boolean result = bedService.deleteBed(1);
    assertTrue(result);
  }
}

