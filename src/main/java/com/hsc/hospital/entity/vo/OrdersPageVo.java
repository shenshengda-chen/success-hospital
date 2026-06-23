package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import lombok.Data;

import java.util.List;

@Data
public class OrdersPageVo extends PageBase {

    private List<OrderVo> orders;

    public void populatePage(IPage<?> iPage, List<OrderVo> orders) {
        super.populatePage(iPage);
        this.orders = orders;
    }
}
