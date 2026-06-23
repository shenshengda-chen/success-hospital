package com.hsc.hospital.service;

import com.hsc.hospital.entity.dto.request.AddArrangeRequest;
import com.hsc.hospital.entity.vo.ArrangeVo;

import java.util.List;

public interface ArrangeService {
    List<ArrangeVo> findArrange(String arTime, String dSection);
    Boolean addArrange(AddArrangeRequest request);
    Boolean deleteArrange(String arId);
}
