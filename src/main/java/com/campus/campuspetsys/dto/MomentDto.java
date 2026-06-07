package com.campus.campuspetsys.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MomentDto {
    @NotNull(message = "动物ID不能为空")
    private Long animalId;

    @NotBlank(message = "内容不能为空")
    private String content;

    private String images;
    private String location;
}
