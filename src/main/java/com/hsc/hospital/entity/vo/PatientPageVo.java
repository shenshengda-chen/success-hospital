package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import com.hsc.hospital.entity.po.Patient;
import lombok.Data;

import java.util.List;

 // 病人分页 返回对象
@Data
public class PatientPageVo extends PageBase {
     // 病人数据
    private List<Patient> patients;
    public void populatePage(IPage iPage) {
        super.populatePage(iPage);
        this.patients = iPage.getRecords();
    }
}

  