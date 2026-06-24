package com.hsc.hospital.entity.vo.user;

import lombok.Data;
import java.util.List;

@Data
public class UnifiedLoginVo {
    private String token;
    private List<String> roles;
    private String defaultRole;
}
