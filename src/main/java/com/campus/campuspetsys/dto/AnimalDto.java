package com.campus.campuspetsys.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AnimalDto {
    @NotBlank(message = "动物名称不能为空")
    private String name;

    @NotBlank(message = "物种不能为空")
    private String species;

    private String firstLocation;
    private String healthStatus;
    private Boolean sterilization;
    private String status;
    private String description;
}
