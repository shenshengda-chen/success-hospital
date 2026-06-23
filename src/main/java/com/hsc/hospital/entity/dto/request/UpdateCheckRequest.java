package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UpdateCheckRequest {

    @JsonProperty("chId")
    private Integer chId;

    @JsonProperty("chName")
    private String chName;

    @JsonProperty("chPrice")
    private Double chPrice;
}
