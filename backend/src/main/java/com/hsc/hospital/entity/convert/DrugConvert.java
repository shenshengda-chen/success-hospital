package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddDrugRequest;
import com.hsc.hospital.entity.dto.request.UpdateDrugRequest;
import com.hsc.hospital.entity.po.Drug;
import com.hsc.hospital.entity.vo.DrugVo;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DrugConvert {

    public DrugVo toVo(Drug drug) {
        if (drug == null) {
            return null;
        }
        DrugVo vo = new DrugVo();
        vo.setDrId(drug.getDrId());
        vo.setDrName(drug.getDrName());
        vo.setDrPrice(drug.getDrPrice());
        vo.setDrNumber(drug.getDrNumber());
        vo.setDrUnit(drug.getDrUnit());
        vo.setDrPublisher(drug.getDrPublisher());
        return vo;
    }

    public List<DrugVo> toVoList(List<Drug> drugs) {
        if (drugs == null || drugs.isEmpty()) {
            return Collections.emptyList();
        }
        return drugs.stream().map(this::toVo).collect(Collectors.toList());
    }

    public Drug toPo(AddDrugRequest request) {
        if (request == null) {
            return null;
        }
        Drug drug = new Drug();
        drug.setDrId(request.getDrId());
        drug.setDrName(request.getDrName());
        drug.setDrPrice(request.getDrPrice());
        drug.setDrNumber(request.getDrNumber());
        drug.setDrUnit(request.getDrUnit());
        drug.setDrPublisher(request.getDrPublisher());
        return drug;
    }

    public Drug toPo(UpdateDrugRequest request) {
        if (request == null) {
            return null;
        }
        Drug drug = new Drug();
        drug.setDrId(request.getDrId());
        drug.setDrName(request.getDrName());
        drug.setDrPrice(request.getDrPrice());
        drug.setDrNumber(request.getDrNumber());
        drug.setDrUnit(request.getDrUnit());
        drug.setDrPublisher(request.getDrPublisher());
        return drug;
    }
}
