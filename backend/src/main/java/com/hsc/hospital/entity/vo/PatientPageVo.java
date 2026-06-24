package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import java.util.List;
import lombok.Data;

@Data
public class PatientPageVo extends PageBase {

  private List<PatientVo> patients;

  public void populatePage(IPage<?> iPage, List<PatientVo> patients) {
    super.populatePage(iPage);
    this.patients = patients;
  }
}
