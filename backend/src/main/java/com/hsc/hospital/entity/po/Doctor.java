package com.hsc.hospital.entity.po;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelTarget;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("doctor_user")
@ExcelTarget("doctor")
public class Doctor {
    @TableId(value = "d_id")
    @Excel(name = "账号")
    private Integer dId;

    @TableField("d_password")
    @Excel(name = "密码")
    private String dPassword;

    @Excel(name = "姓名")
    private String dName;

    @Excel(name = "性别")
    private String dGender;

    @Excel(name = "身份证号码")
    private String dCard;

    @Excel(name = "邮箱")
    private String dEmail;

    @Excel(name = "手机号")
    private String dPhone;

    @Excel(name = "职位")
    private String dPost;

    @Excel(name = "简介")
    private String dIntroduction;

    @Excel(name = "科室")
    private String dSection;

    @Excel(name = "是否在职", replace = {"在职_1", "离职_0"})
    private Integer dState;

    @Excel(name = "挂号价格")
    private Double dPrice;

    @Excel(name = "评价人数")
    private Integer dPeople;

    @Excel(name = "总分")
    private Double dStar;

    @Excel(name = "平均分")
    private Double dAvgStar;

    @TableField(exist = false)
    private String arrangeId;
}
