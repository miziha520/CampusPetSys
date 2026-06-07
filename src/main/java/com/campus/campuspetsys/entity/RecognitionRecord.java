package com.campus.campuspetsys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("recognition_record")
public class RecognitionRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long animalId;
    private Long userId;
    private String sourceType;
    private String imageUrl;
    private Boolean matched;
    private Boolean cloudEnabled;
    private String cloudProvider;
    private String cloudAnimalName;
    private Double cloudScore;
    private String resultMessage;
    private LocalDateTime createTime;
}
