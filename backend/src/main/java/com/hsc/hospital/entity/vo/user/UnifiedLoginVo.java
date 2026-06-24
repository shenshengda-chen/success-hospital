package com.hsc.hospital.entity.vo.user;

import java.util.List;
import lombok.Data;

@Data
public class UnifiedLoginVo {
  private String token;
  private List<String> roles;
  private String defaultRole;
}
