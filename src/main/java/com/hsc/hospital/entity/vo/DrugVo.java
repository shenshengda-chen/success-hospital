package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DrugVo {

    @JsonProperty("drId")
    private Integer drId;

    @JsonProperty("drName")
    private String drName;

    @JsonProperty("drPrice")
    private Double drPrice;

    @JsonProperty("drNumber")
    private Integer drNumber;

    @JsonProperty("drUnit")
    private String drUnit;

    @JsonProperty("drPublisher")
    private String drPublisher;
}
