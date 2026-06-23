package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("orders")
public class Orders {

    @TableId(value = "o_id")
    private int oId;

    private int pId;
    private int dId;
    private String oRecord;
    private String oStart;
    private String oEnd;
    private Integer oState;
    private String oDrug;
    private String oCheck;
    private Double oTotalPrice;
    private Integer oPriceState;

    @TableField(exist = false)
    private Integer countGender;

    private String oAdvice;

    @TableField(exist = false)
    private Doctor doctor;

    @TableField(exist = false)
    private Patient patient;

    @TableField(exist = false)
    private Integer countSection;

    @TableField(exist = false)
    private String dName;

    @TableField(exist = false)
    private String pName;
}
