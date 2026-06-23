package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DoctorVo {

    @JsonProperty("dId")
    private Integer dId;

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

    @JsonProperty("dState")
    private Integer dState;

    @JsonProperty("dPrice")
    private Double dPrice;

    @JsonProperty("dPeople")
    private Integer dPeople;

    @JsonProperty("dStar")
    private Double dStar;

    @JsonProperty("dAvgStar")
    private Double dAvgStar;

    @JsonProperty("arrangeId")
    private String arrangeId;
}
