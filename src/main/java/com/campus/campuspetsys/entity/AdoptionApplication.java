package com.campus.campuspetsys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("adoption_application")
public class AdoptionApplication {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long animalId;
    private Long applicantId;
    private String status;          // pending/approved/rejected
    private String applicantName;
    private String applicantPhone;
    private String applicantAddress;
    private String reason;
    private String reviewRemark;
    private LocalDateTime applyTime;
    private LocalDateTime reviewTime;
}