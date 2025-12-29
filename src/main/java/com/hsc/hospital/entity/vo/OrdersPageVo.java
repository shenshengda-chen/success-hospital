package com.hsc.hospital.entity.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hsc.hospital.entity.vo.base.PageBase;
import com.hsc.hospital.entity.po.Orders;
import lombok.Data;

import java.util.List;


 // 挂号单分页 返回对象

@Data
public class OrdersPageVo extends PageBase {
     // 挂号单数据
    private List<Orders> orders;
    public void populatePage(IPage iPage) {
        super.populatePage(iPage);
        this.orders = iPage.getRecords();
    }

}

  