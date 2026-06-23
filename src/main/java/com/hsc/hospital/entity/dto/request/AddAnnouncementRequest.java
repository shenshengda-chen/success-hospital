package com.hsc.hospital.entity.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddAnnouncementRequest {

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
}
