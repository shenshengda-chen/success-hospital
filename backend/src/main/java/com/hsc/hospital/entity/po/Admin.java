package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("admin_user")
public class Admin {
    @TableId(value = "a_id")
    private Integer aId;

    private String aPassword;
    private String aName;
    private String aGender;
    private String aCard;
    private String aEmail;
    private String aPhone;
}
