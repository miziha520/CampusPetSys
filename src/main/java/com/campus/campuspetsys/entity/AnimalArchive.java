package com.campus.campuspetsys.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("animal_archive")
public class AnimalArchive {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String species;
    private LocalDateTime firstFoundTime;
    private String firstLocation;
    private String healthStatus;
    private Boolean sterilization;
    private String status;          // 在校/领养/失踪/毕业
    private String coverImgUrl;
    private String featureVector;
    private String description;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}