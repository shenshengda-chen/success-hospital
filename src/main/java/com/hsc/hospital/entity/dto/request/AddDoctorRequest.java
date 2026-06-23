package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddDoctorRequest {

    @JsonProperty("dId")
    private Integer dId;

    @JsonProperty("dPassword")
    private String dPassword;

    @JsonProperty("dName")
    private String dName;

    @JsonProperty("dGender")
    private String dGender;

    @JsonProperty("dCard")
    private String dCard;

    @JsonProperty("dEmail")
    private String dEmail;

    @JsonProperty("dPhone")
    private String dPhone;

    @JsonProperty("dPost")
    private String dPost;

    @JsonProperty("dIntroduction")
    private String dIntroduction;

    @JsonProperty("dSection")
    private String dSection;

    @JsonProperty("dPrice")
    private Double dPrice;
}
