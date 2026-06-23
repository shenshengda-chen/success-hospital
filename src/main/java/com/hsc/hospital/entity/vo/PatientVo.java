package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PatientVo {

    @JsonProperty("pId")
    private Integer pId;

    @JsonProperty("pName")
    private String pName;

    @JsonProperty("pGender")
    private String pGender;

    @JsonProperty("pCard")
    private String pCard;

    @JsonProperty("pEmail")
    private String pEmail;

    @JsonProperty("pPhone")
    private String pPhone;

    @JsonProperty("pState")
    private Integer pState;

    @JsonProperty("pBirthday")
    private String pBirthday;

    @JsonProperty("pAge")
    private Integer pAge;
}
