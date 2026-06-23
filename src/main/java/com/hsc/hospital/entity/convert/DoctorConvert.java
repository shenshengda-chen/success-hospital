package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdateDoctorRequest;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.vo.DoctorVo;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DoctorConvert {

    public DoctorVo toVo(Doctor doctor) {
        if (doctor == null) {
            return null;
        }
        DoctorVo vo = new DoctorVo();
        vo.setDId(doctor.getDId());
        vo.setDName(doctor.getDName());
        vo.setDGender(doctor.getDGender());
        vo.setDCard(doctor.getDCard());
        vo.setDEmail(doctor.getDEmail());
        vo.setDPhone(doctor.getDPhone());
        vo.setDPost(doctor.getDPost());
        vo.setDIntroduction(doctor.getDIntroduction());
        vo.setDSection(doctor.getDSection());
        vo.setDState(doctor.getDState());
        vo.setDPrice(doctor.getDPrice());
        vo.setDPeople(doctor.getDPeople());
        vo.setDStar(doctor.getDStar());
        vo.setDAvgStar(doctor.getDAvgStar());
        vo.setArrangeId(doctor.getArrangeId());
        return vo;
    }

    public List<DoctorVo> toVoList(List<Doctor> doctors) {
        if (doctors == null || doctors.isEmpty()) {
            return Collections.emptyList();
        }
        return doctors.stream().map(this::toVo).collect(Collectors.toList());
    }

    public Doctor toPo(AddDoctorRequest request) {
        if (request == null) {
            return null;
        }
        Doctor doctor = new Doctor();
        doctor.setDId(request.getDId());
        doctor.setDPassword(request.getDPassword());
        doctor.setDName(request.getDName());
        doctor.setDGender(request.getDGender());
        doctor.setDCard(request.getDCard());
        doctor.setDEmail(request.getDEmail());
        doctor.setDPhone(request.getDPhone());
        doctor.setDPost(request.getDPost());
        doctor.setDIntroduction(request.getDIntroduction());
        doctor.setDSection(request.getDSection());
        doctor.setDPrice(request.getDPrice());
        return doctor;
    }

    public Doctor toPo(UpdateDoctorRequest request) {
        if (request == null) {
            return null;
        }
        Doctor doctor = new Doctor();
        doctor.setDId(request.getDId());
        doctor.setDName(request.getDName());
        doctor.setDGender(request.getDGender());
        doctor.setDCard(request.getDCard());
        doctor.setDEmail(request.getDEmail());
        doctor.setDPhone(request.getDPhone());
        doctor.setDPost(request.getDPost());
        doctor.setDIntroduction(request.getDIntroduction());
        doctor.setDSection(request.getDSection());
        doctor.setDState(request.getDState());
        doctor.setDPrice(request.getDPrice());
        doctor.setDPeople(request.getDPeople());
        doctor.setDStar(request.getDStar());
        doctor.setDAvgStar(request.getDAvgStar());
        return doctor;
    }
}
