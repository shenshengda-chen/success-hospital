package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import java.util.List;
import lombok.Data;

@Data
public class DrugPageVo extends PageBase {

  private List<DrugVo> drugs;

  public void populatePage(IPage<?> iPage, List<DrugVo> drugs) {
    super.populatePage(iPage);
    this.drugs = drugs;
  }
}
