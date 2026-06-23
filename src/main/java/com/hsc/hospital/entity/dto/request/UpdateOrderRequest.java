package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UpdateOrderRequest {

    @JsonProperty("oId")
    private Integer oId;

    @JsonProperty("oRecord")
    private String oRecord;

    @JsonProperty("oDrug")
    private String oDrug;

    @JsonProperty("oCheck")
    private String oCheck;

    @JsonProperty("oTotalPrice")
    private Double oTotalPrice;

    @JsonProperty("oAdvice")
    private String oAdvice;
}
