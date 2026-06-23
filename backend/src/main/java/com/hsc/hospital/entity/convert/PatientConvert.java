package com.hsc.hospital.entity.convert;

import com.hsc.hospital.entity.dto.request.AddPatientRequest;
import com.hsc.hospital.entity.dto.request.UpdatePatientRequest;
import com.hsc.hospital.entity.po.Patient;
import com.hsc.hospital.entity.vo.PatientVo;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PatientConvert {

    public PatientVo toVo(Patient patient) {
        if (patient == null) {
            return null;
        }
        PatientVo vo = new PatientVo();
        vo.setPId(patient.getPId());
        vo.setPName(patient.getPName());
        vo.setPGender(patient.getPGender());
        vo.setPCard(patient.getPCard());
        vo.setPEmail(patient.getPEmail());
        vo.setPPhone(patient.getPPhone());
        vo.setPState(patient.getPState());
        vo.setPBirthday(patient.getPBirthday());
        vo.setPAge(patient.getPAge());
        return vo;
    }

    public List<PatientVo> toVoList(List<Patient> patients) {
        if (patients == null || patients.isEmpty()) {
            return Collections.emptyList();
        }
        return patients.stream().map(this::toVo).collect(Collectors.toList());
    }

    public Patient toPo(AddPatientRequest request) {
        if (request == null) {
            return null;
        }
        Patient patient = new Patient();
        patient.setPId(request.getPId());
        patient.setPPassword(request.getPPassword());
        patient.setPName(request.getPName());
        patient.setPGender(request.getPGender());
        patient.setPCard(request.getPCard());
        patient.setPEmail(request.getPEmail());
        patient.setPPhone(request.getPPhone());
        patient.setPBirthday(request.getPBirthday());
        return patient;
    }

    public Patient toPo(UpdatePatientRequest request) {
        if (request == null) {
            return null;
        }
        Patient patient = new Patient();
        patient.setPId(request.getPId());
        patient.setPName(request.getPName());
        patient.setPGender(request.getPGender());
        patient.setPCard(request.getPCard());
        patient.setPEmail(request.getPEmail());
        patient.setPPhone(request.getPPhone());
        patient.setPState(request.getPState());
        patient.setPBirthday(request.getPBirthday());
        patient.setPAge(request.getPAge());
        return patient;
    }
}
