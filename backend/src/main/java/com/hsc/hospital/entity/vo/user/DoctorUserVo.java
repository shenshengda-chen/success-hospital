package com.hsc.hospital.entity.vo.user;

import lombok.Data;
//医生登录 返回对象
@Data
public class DoctorUserVo {
    private Integer dId;
    private String aName;
    //生成的账号token（验签）
    private String token;

}

  