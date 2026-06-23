package com.hsc.hospital.entity.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

@Data
@TableName("bed")
public class Bed {
    @TableId(value = "b_id")
    private Integer bId;

    private Integer pId;
    private Integer dId;
    private Integer bState;
    private String bStart;
    private String bReason;

    @Version
    private Integer version;
}
