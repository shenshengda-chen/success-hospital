package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@TableName("bed")
public class Bed {
    @TableId(value = "b_id")
    @JsonProperty("bId")
    private Integer bId;

    @JsonProperty("pId")
    private Integer pId;

    @JsonProperty("dId")
    private Integer dId;

    @JsonProperty("bState")
    private Integer bState;

    @JsonProperty("bStart")
    private String bStart;

    @JsonProperty("bReason")
    private String bReason;

    @Version
    private Integer version;
}