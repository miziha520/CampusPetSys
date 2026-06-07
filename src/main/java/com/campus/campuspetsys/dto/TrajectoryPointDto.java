package com.campus.campuspetsys.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TrajectoryPointDto {
    private Long momentId;
    private Long animalId;
    private String location;
    private LocalDateTime createTime;
    private String images;
    private String content;
}
