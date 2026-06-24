package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import java.util.List;
import lombok.Data;

@Data
public class ChecksPageVo extends PageBase {

  private List<CheckVo> checks;

  public void populatePage(IPage<?> iPage, List<CheckVo> checks) {
    super.populatePage(iPage);
    this.checks = checks;
  }
}
