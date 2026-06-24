package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import java.util.List;
import lombok.Data;

@Data
public class DoctorPageVo extends PageBase {

  private List<DoctorVo> doctors;

  public void populatePage(IPage<?> iPage, List<DoctorVo> doctors) {
    super.populatePage(iPage);
    this.doctors = doctors;
  }
}
