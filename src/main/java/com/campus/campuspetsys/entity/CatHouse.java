package com.campus.campuspetsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cat_house")
public class CatHouse {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String locationDesc;
    private String deviceStatus;
    private String keeperName;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}