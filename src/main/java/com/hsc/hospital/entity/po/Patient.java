package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

//患者
//定义 Java 对象的字段在序列化成 JSON 时的名称，或 JSON 数据反序列化成 Java 对象时的匹配名称
//防止接口序列化时候，变成 "pid","ppassword" 格式
@Data
@TableName("patient_user")
public class Patient {
    //主键 (患者账号)
    @TableId(value = "p_id")
    @JsonProperty("pId")
    private int pId;
    //密码
    @TableField("p_password")
    @JsonProperty("pPassword")
    private String pPassword;
    //名字
    @JsonProperty("pName")
    private String pName;
    //性别
    @JsonProperty("pGender")
    private String pGender;
    //证件号码
    @JsonProperty("pCard")
    private String pCard;
    //邮箱
    @JsonProperty("pEmail")
    private String pEmail;
    // 手机号
    @JsonProperty("pPhone")
    private String pPhone;
    //账号状态
    @JsonProperty("pState")
    private Integer pState;
    // 生日
    @JsonProperty("pBirthday")
    private String pBirthday;
    // 年龄
    @JsonProperty("pAge")
    private Integer pAge;

}
