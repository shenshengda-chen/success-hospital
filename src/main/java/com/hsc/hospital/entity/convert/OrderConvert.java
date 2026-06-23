package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddOrderRequest;
import com.hsc.hospital.entity.dto.request.UpdateOrderRequest;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.vo.OrderVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderConvert {

    private final DoctorConvert doctorConvert;
    private final PatientConvert patientConvert;

    public OrderVo toVo(Orders order) {
        if (order == null) {
            return null;
        }
        OrderVo vo = new OrderVo();
        vo.setOId(order.getOId());
        vo.setPId(order.getPId());
        vo.setDId(order.getDId());
        vo.setORecord(order.getORecord());
        vo.setOStart(order.getOStart());
        vo.setOEnd(order.getOEnd());
        vo.setOState(order.getOState());
        vo.setODrug(order.getODrug());
        vo.setOCheck(order.getOCheck());
        vo.setOTotalPrice(order.getOTotalPrice());
        vo.setOPriceState(order.getOPriceState());
        vo.setCountGender(order.getCountGender());
        vo.setOAdvice(order.getOAdvice());
        vo.setDName(order.getDName());
        vo.setPName(order.getPName());
        vo.setCountSection(order.getCountSection());
        if (order.getDoctor() != null) {
            vo.setDoctor(doctorConvert.toVo(order.getDoctor()));
        }
        if (order.getPatient() != null) {
            vo.setPatient(patientConvert.toVo(order.getPatient()));
        }
        return vo;
    }

    public List<OrderVo> toVoList(List<Orders> orders) {
        if (orders == null || orders.isEmpty()) {
            return Collections.emptyList();
        }
        return orders.stream().map(this::toVo).collect(Collectors.toList());
    }

    public Orders toPo(AddOrderRequest request) {
        if (request == null) {
            return null;
        }
        Orders order = new Orders();
        order.setPId(request.getPId());
        order.setDId(request.getDId());
        order.setOStart(request.getOStart());
        order.setORecord(request.getORecord());
        return order;
    }

    public Orders toPo(UpdateOrderRequest request) {
        if (request == null) {
            return null;
        }
        Orders order = new Orders();
        order.setOId(request.getOId());
        order.setORecord(request.getORecord());
        order.setODrug(request.getODrug());
        order.setOCheck(request.getOCheck());
        order.setOTotalPrice(request.getOTotalPrice());
        order.setOAdvice(request.getOAdvice());
        return order;
    }
}
