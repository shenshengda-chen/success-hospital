package com.hsc.hospital.entity.vo;

import com.hsc.hospital.entity.po.Doctor;
import lombok.Data;

import java.util.List;

/**
 * 医生列表 返回对象
 */
@Data
public class DoctorListVo {
    private List<Doctor> doctors;
}

  