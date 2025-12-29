package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Date;

@Data
@TableName("announcement")
public class Announcement {
    //公告ID - 使用数据库自增
    @TableId(value = "id", type = IdType.AUTO)
    @JsonProperty("id")
    private Integer id;

    //公告标题
    @JsonProperty("title")
    private String title;

    //公告内容
    @JsonProperty("content")
    private String content;

    //发布者ID
    @JsonProperty("publisherId")
    private Integer publisherId;

    //发布者姓名
    @JsonProperty("publisherName")
    private String publisherName;

    //接收对象类型：all-全部，doctor-医生，patient-病人
    @JsonProperty("targetType")
    private String targetType;

    //发布时间
    @JsonProperty("publishTime")
    private Date publishTime;

    //状态：1-正常，0-删除
    @JsonProperty("status")
    private Integer status;
}
