package com.hsc.hospital.service;

import com.hsc.hospital.entity.dto.request.AddPatientRequest;
import com.hsc.hospital.entity.dto.request.UpdatePasswordRequest;
import com.hsc.hospital.entity.dto.request.UpdatePatientRequest;
import com.hsc.hospital.entity.vo.PatientPageVo;
import com.hsc.hospital.entity.vo.PatientVo;
import com.hsc.hospital.entity.vo.user.PatientUserVo;

import java.util.List;

public interface PatientUserService {
    PatientUserVo login(Integer pId, String pPassword);
    PatientPageVo findPatientPage(Integer pageNum, Integer pageSize, String query);
    Boolean deletePatient(int pId);
    PatientVo findPatientById(Integer pId);
    Boolean addPatient(AddPatientRequest request);
    List<Integer> patientAge();
    Boolean updatePatient(UpdatePatientRequest request);
    Boolean updatePassword(Integer pId, String pPassword);
    Boolean updatePasswordWithVerify(UpdatePasswordRequest request);
}
