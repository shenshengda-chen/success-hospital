package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddArrangeRequest {

    @JsonProperty("arId")
    private String arId;

    @JsonProperty("arTime")
    private String arTime;

    @JsonProperty("dId")
    private Integer dId;

    @JsonProperty("totalSlots")
    private Integer totalSlots;
}
