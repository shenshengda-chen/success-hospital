package com.hsc.hospital.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
public class AnnouncementListVo {

  @JsonProperty("announcementList")
  private List<AnnouncementVo> announcementList;
}
