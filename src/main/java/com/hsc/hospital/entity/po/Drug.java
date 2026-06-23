package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("drug")
public class Drug {
    @TableId(value = "dr_id")
    private int drId;

    private String drName;
    private double drPrice;
    private int drNumber;
    private String drUnit;
    private String drPublisher;
}
