package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CheckVo {

    @JsonProperty("chId")
    private Integer chId;

    @JsonProperty("chName")
    private String chName;

    @JsonProperty("chPrice")
    private Double chPrice;
}
