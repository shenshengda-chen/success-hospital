package com.hsc.hospital.service;

import com.hsc.hospital.entity.dto.request.AddDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdateDoctorRequest;
import com.hsc.hospital.entity.dto.request.UpdatePasswordRequest;
import com.hsc.hospital.entity.vo.DoctorListVo;
import com.hsc.hospital.entity.vo.DoctorPageVo;
import com.hsc.hospital.entity.vo.DoctorVo;
import com.hsc.hospital.entity.vo.user.DoctorUserVo;

import java.util.List;

public interface DoctorUserService {
    DoctorUserVo login(Integer dId, String dPassword);
    DoctorPageVo findDoctorPage(Integer pageNum, Integer pageSize, String query);
    DoctorVo findDoctor(Integer dId);
    Boolean addDoctor(AddDoctorRequest request);
    Boolean deleteDoctor(int dId);
    Boolean updateDoctor(UpdateDoctorRequest request);
    DoctorListVo findDoctorBySection(String dSection);
    List<String> findAllSections();
    DoctorPageVo findDoctorBySectionPage(
            Integer pageNum, Integer pageSize, String dName, String arrangeDate, String dSection
    );
    Boolean updateStar(Integer dId, Double dStar);
    Boolean updatePassword(Integer dId, String dPassword);
    Boolean updatePasswordWithVerify(UpdatePasswordRequest request);
}
