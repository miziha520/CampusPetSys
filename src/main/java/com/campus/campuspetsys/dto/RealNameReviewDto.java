package com.campus.campuspetsys.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RealNameReviewDto {
    @NotBlank(message = "审核状态不能为空")
    private String status;

    @Size(max = 255, message = "审核备注长度不能超过255位")
    private String remark;
}
