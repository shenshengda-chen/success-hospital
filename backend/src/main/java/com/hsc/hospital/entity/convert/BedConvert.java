package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddBedRequest;
import com.hsc.hospital.entity.dto.request.UpdateBedRequest;
import com.hsc.hospital.entity.po.Bed;
import com.hsc.hospital.entity.vo.BedVo;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BedConvert {

    public BedVo toVo(Bed bed) {
        if (bed == null) {
            return null;
        }
        BedVo vo = new BedVo();
        vo.setBId(bed.getBId());
        vo.setPId(bed.getPId());
        vo.setDId(bed.getDId());
        vo.setBState(bed.getBState());
        vo.setBStart(bed.getBStart());
        vo.setBReason(bed.getBReason());
        return vo;
    }

    public List<BedVo> toVoList(List<Bed> beds) {
        if (beds == null || beds.isEmpty()) {
            return Collections.emptyList();
        }
        return beds.stream().map(this::toVo).collect(Collectors.toList());
    }

    public Bed toPo(AddBedRequest request) {
        if (request == null) {
            return null;
        }
        Bed bed = new Bed();
        bed.setBId(request.getBId());
        bed.setPId(request.getPId());
        bed.setDId(request.getDId());
        bed.setBState(request.getBState());
        bed.setBStart(request.getBStart());
        bed.setBReason(request.getBReason());
        return bed;
    }

    public Bed toPo(UpdateBedRequest request) {
        if (request == null) {
            return null;
        }
        Bed bed = new Bed();
        bed.setBId(request.getBId());
        bed.setPId(request.getPId());
        bed.setDId(request.getDId());
        bed.setBState(request.getBState());
        bed.setBStart(request.getBStart());
        bed.setBReason(request.getBReason());
        return bed;
    }
}
