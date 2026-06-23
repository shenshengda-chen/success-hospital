package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ArrangeVo {

    @JsonProperty("arId")
    private String arId;

    @JsonProperty("arTime")
    private String arTime;

    @JsonProperty("dId")
    private Integer dId;

    @JsonProperty("totalSlots")
    private Integer totalSlots;

    @JsonProperty("remainingSlots")
    private Integer remainingSlots;

    @JsonProperty("doctor")
    private DoctorVo doctor;
}
