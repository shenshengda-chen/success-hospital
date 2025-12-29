package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

//定义 Java 对象的字段在序列化成 JSON 时的名称，或 JSON 数据反序列化成 Java 对象时的匹配名称
//防止接口序列化时候，变成 "pid","ppassword" 格式
// 管理员
@Data
@TableName("admin_user")
public class Admin {
    //主键 (管理员账号)
    @TableId(value = "a_id")
    private Integer aId;
    //管理员密码
    @JsonProperty("aPassword")
    private String aPassword;
    //管理员名字
    @JsonProperty("aName")
    private String aName;
    //管理员性别
    @JsonProperty("aGender")
    private String aGender;
    //证件号码
    @JsonProperty("aCard")
    private String aCard;
    //邮箱
    @JsonProperty("aEmail")
    private String aEmail;
    //手机号码
    @JsonProperty("aPhone")
    private String aPhone;

}
