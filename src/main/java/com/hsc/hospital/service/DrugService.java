package com.hsc.hospital.service;

import com.hsc.hospital.entity.dto.request.AddDrugRequest;
import com.hsc.hospital.entity.dto.request.UpdateDrugRequest;
import com.hsc.hospital.entity.vo.DrugPageVo;
import com.hsc.hospital.entity.vo.DrugVo;

public interface DrugService {
    DrugPageVo findDrugsPage(Integer pageNum, Integer pageSize, String drName);
    DrugVo findDrug(Integer drId);
    Boolean reduceDrugNumber(Integer drId, Integer usedNumber);
    Boolean addDrug(AddDrugRequest request);
    Boolean deleteDrug(Integer drId);
    Boolean modifyDrug(UpdateDrugRequest request);
}
