package com.hsc.hospital.service;

import com.hsc.hospital.entity.dto.request.AddBedRequest;
import com.hsc.hospital.entity.dto.request.UpdateBedRequest;
import com.hsc.hospital.entity.vo.BedPageVo;
import com.hsc.hospital.entity.vo.BedVo;

import java.util.List;

public interface BedService {
    List<BedVo> findEmptyBed();
    List<BedVo> findBedByPid(Integer pId);
    BedPageVo findAllBeds(Integer pageNum, Integer pageSize, String query);
    BedVo findBed(Integer bId);
    Boolean addBed(AddBedRequest request);
    Boolean updateBed(UpdateBedRequest request);
    Boolean deleteBed(Integer bId);
    Boolean clearBed(int bId);
    Integer countBed(String bStart);
}
