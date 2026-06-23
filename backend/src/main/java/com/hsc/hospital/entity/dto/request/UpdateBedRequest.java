package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UpdateBedRequest {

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
}
