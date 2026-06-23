package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddOrderRequest {

    @JsonProperty("pId")
    private Integer pId;

    @JsonProperty("dId")
    private Integer dId;

    @JsonProperty("oStart")
    private String oStart;

    @JsonProperty("oRecord")
    private String oRecord;

    @JsonProperty("arId")
    private String arId;
}
