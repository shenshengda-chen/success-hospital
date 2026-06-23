package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "checks")
public class Checks {
    @TableId(value = "ch_id")
    private int chId;

    private String chName;
    private Double chPrice;
}
