package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("patient_user")
public class Patient {
    @TableId(value = "p_id")
    private int pId;

    @TableField("p_password")
    private String pPassword;

    private String pName;
    private String pGender;
    private String pCard;
    private String pEmail;
    private String pPhone;
    private Integer pState;
    private String pBirthday;
    private Integer pAge;
}
