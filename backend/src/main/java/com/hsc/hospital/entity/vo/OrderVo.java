package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OrderVo {

    @JsonProperty("oId")
    private Integer oId;

    @JsonProperty("pId")
    private Integer pId;

    @JsonProperty("dId")
    private Integer dId;

    @JsonProperty("oRecord")
    private String oRecord;

    @JsonProperty("oStart")
    private String oStart;

    @JsonProperty("oEnd")
    private String oEnd;

    @JsonProperty("oState")
    private Integer oState;

    @JsonProperty("oDrug")
    private String oDrug;

    @JsonProperty("oCheck")
    private String oCheck;

    @JsonProperty("oTotalPrice")
    private Double oTotalPrice;

    @JsonProperty("oPriceState")
    private Integer oPriceState;

    @JsonProperty("countGender")
    private Integer countGender;

    @JsonProperty("oAdvice")
    private String oAdvice;

    @JsonProperty("dName")
    private String dName;

    @JsonProperty("pName")
    private String pName;

    @JsonProperty("countSection")
    private Integer countSection;

    @JsonProperty("doctor")
    private DoctorVo doctor;

    @JsonProperty("patient")
    private PatientVo patient;
}
