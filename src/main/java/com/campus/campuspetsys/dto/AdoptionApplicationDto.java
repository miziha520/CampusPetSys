package com.campus.campuspetsys.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdoptionApplicationDto {
    private Long id;
    private Long animalId;
    private String animalName;
    private Long applicantId;
    private String status;
    private String applicantName;
    private String applicantPhone;
    private String applicantAddress;
    private String reason;
    private String reviewRemark;
    private LocalDateTime applyTime;
    private LocalDateTime reviewTime;
}
