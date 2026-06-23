package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;

@Data
public class AnnouncementVo {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("content")
    private String content;

    @JsonProperty("publisherId")
    private Integer publisherId;

    @JsonProperty("publisherName")
    private String publisherName;

    @JsonProperty("targetType")
    private String targetType;

    @JsonProperty("publishTime")
    private Date publishTime;

    @JsonProperty("status")
    private Integer status;
}
