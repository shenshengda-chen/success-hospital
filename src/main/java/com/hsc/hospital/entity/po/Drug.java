package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;


@Data
@TableName("drug")
public class Drug {
    @TableId(value = "dr_id")
    @JsonProperty("drId")
    private int drId;

    @JsonProperty("drName")
    private String drName;

    @JsonProperty("drPrice")
    private double drPrice;

    @JsonProperty("drNumber")
    private int drNumber;
    // 单位
    @JsonProperty("drUnit")
    private String drUnit;
    // 出版商
    @JsonProperty("drPublisher")
    private String drPublisher;

}
