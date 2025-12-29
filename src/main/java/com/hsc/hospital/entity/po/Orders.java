package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

// 挂号单
@Data
@TableName("orders")
public class Orders {

    @TableId(value = "o_id")
    @JsonProperty("oId")
    private int oId;

    @JsonProperty("pId")
    private int pId;

    @JsonProperty("dId")
    private int dId;
    /**
     * 挂号记录
     */
    @JsonProperty("oRecord")
    private String oRecord;

    @JsonProperty("oStart")
    private String oStart;

    @JsonProperty("oEnd")
    private String oEnd;

    @JsonProperty("oState")
    private Integer oState;

    @JsonProperty("oDrug")
    private String oDrug;

    @JsonProperty("oCheck")
    private String oCheck;

    @JsonProperty("oTotalPrice")
    private Double oTotalPrice;

    @JsonProperty("oPriceState")
    private Integer oPriceState;

    @JsonProperty("countGender")
    @TableField(exist = false)
    private Integer countGender;

    @JsonProperty("oAdvice")
    private String oAdvice;

/*    - 设计意图：用于存储多表联查结果，方便业务层直接使用关联对象
  - 使用场景：查询订单时，同时查询关联的医生和患者信息
   - 优势：避免多次查询数据库，提高性能，简化业务代码 */
    //医生 多表查询用  患者 多表查询用

    @TableField(exist = false)
    private Doctor doctor;

    @TableField(exist = false)
    private Patient patient;

    //挂号科室人数统计
    @TableField(exist = false)
    private Integer countSection;

     // 医生名称
    @JsonProperty("dName")
    @TableField(exist = false)
    private String dName;

     // 患者名称

    @JsonProperty("pName")
    @TableField(exist = false)
    private String pName;

}
