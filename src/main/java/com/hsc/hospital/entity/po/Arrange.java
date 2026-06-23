package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("arrange")
public class Arrange {
    @TableId(value = "ar_id")
    private String arId;

    private String arTime;
    private Integer dId;

    @TableField(exist = false)
    private Doctor doctor;

    private Integer totalSlots;
    private Integer remainingSlots;
}
