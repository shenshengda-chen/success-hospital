package com.hsc.hospital.entity.vo.user;

import lombok.Data;
 // 管理员登录 返回对象
@Data
public class AdminUserVo {
    private Integer aId;
    private String aName;
    //生成的账号token（验签）
    private String token;

}

  