package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import lombok.Data;

import java.util.List;

@Data
public class BedPageVo extends PageBase {

    private List<BedVo> beds;

    public void populatePage(IPage<?> iPage, List<BedVo> beds) {
        super.populatePage(iPage);
        this.beds = beds;
    }
}
