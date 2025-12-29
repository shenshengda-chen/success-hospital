package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import com.hsc.hospital.entity.po.Bed;
import lombok.Data;

import java.util.List;
     //病床分页 返回对象
@Data
public class BedPageVo extends PageBase {
     //病床
    private List<Bed> beds;
    public void populatePage(IPage iPage) {
        super.populatePage(iPage);
        this.beds = iPage.getRecords();
    }

}

  