package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("announcement")
public class Announcement {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String title;
    private String content;
    private Integer publisherId;
    private String publisherName;
    private String targetType;
    private Date publishTime;
    private Integer status;
}
