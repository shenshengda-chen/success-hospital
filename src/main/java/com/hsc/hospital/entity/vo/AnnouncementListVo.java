package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class AnnouncementListVo {

    @JsonProperty("announcementList")
    private List<AnnouncementVo> announcementList;
}
