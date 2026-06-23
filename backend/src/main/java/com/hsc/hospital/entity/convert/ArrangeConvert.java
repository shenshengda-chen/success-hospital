package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddArrangeRequest;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.vo.ArrangeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ArrangeConvert {

    private final DoctorConvert doctorConvert;

    public ArrangeVo toVo(Arrange arrange) {
        if (arrange == null) {
            return null;
        }
        ArrangeVo vo = new ArrangeVo();
        vo.setArId(arrange.getArId());
        vo.setArTime(arrange.getArTime());
        vo.setDId(arrange.getDId());
        vo.setTotalSlots(arrange.getTotalSlots());
        vo.setRemainingSlots(arrange.getRemainingSlots());
        if (arrange.getDoctor() != null) {
            vo.setDoctor(doctorConvert.toVo(arrange.getDoctor()));
        }
        return vo;
    }

    public List<ArrangeVo> toVoList(List<Arrange> arranges) {
        if (arranges == null || arranges.isEmpty()) {
            return Collections.emptyList();
        }
        return arranges.stream().map(this::toVo).collect(Collectors.toList());
    }

    public Arrange toPo(AddArrangeRequest request) {
        if (request == null) {
            return null;
        }
        Arrange arrange = new Arrange();
        arrange.setArId(request.getArId());
        arrange.setArTime(request.getArTime());
        arrange.setDId(request.getDId());
        arrange.setTotalSlots(request.getTotalSlots());
        return arrange;
    }
}
