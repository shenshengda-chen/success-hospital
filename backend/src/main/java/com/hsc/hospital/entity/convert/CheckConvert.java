package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddCheckRequest;
import com.hsc.hospital.entity.dto.request.UpdateCheckRequest;
import com.hsc.hospital.entity.po.Checks;
import com.hsc.hospital.entity.vo.CheckVo;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CheckConvert {

    public CheckVo toVo(Checks checks) {
        if (checks == null) {
            return null;
        }
        CheckVo vo = new CheckVo();
        vo.setChId(checks.getChId());
        vo.setChName(checks.getChName());
        vo.setChPrice(checks.getChPrice());
        return vo;
    }

    public List<CheckVo> toVoList(List<Checks> checksList) {
        if (checksList == null || checksList.isEmpty()) {
            return Collections.emptyList();
        }
        return checksList.stream().map(this::toVo).collect(Collectors.toList());
    }

    public Checks toPo(AddCheckRequest request) {
        if (request == null) {
            return null;
        }
        Checks checks = new Checks();
        checks.setChId(request.getChId());
        checks.setChName(request.getChName());
        checks.setChPrice(request.getChPrice());
        return checks;
    }

    public Checks toPo(UpdateCheckRequest request) {
        if (request == null) {
            return null;
        }
        Checks checks = new Checks();
        checks.setChId(request.getChId());
        checks.setChName(request.getChName());
        checks.setChPrice(request.getChPrice());
        return checks;
    }
}
