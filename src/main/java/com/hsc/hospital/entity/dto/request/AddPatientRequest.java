package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddPatientRequest {

    @JsonProperty("pId")
    private Integer pId;

    @JsonProperty("pPassword")
    private String pPassword;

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

    @JsonProperty("pBirthday")
    private String pBirthday;
}
