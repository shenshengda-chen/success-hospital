package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.po.Drug;
import lombok.Data;

import java.util.List;

  //药物分页
@Data
public class DrugPageVo extends BedPageVo {
     //药物数据
    private List<Drug> drugs;

    public void populatePage(IPage iPage) {
        super.populatePage(iPage);
        this.drugs = iPage.getRecords();
    }

}

  