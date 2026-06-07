package com.campus.campuspetsys.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserProfileDto {
    @NotBlank(message = "用户名不能为空")
    @Size(max = 20, message = "用户名长度不能超过20位")
    private String username;

    @Size(max = 50, message = "昵称长度不能超过50位")
    private String nickname;

    @Size(max = 255, message = "头像地址长度不能超过255位")
    private String avatar;

    @Size(max = 20, message = "手机号长度不能超过20位")
    private String phone;

    private Boolean realNameAuth;

    @Size(max = 50, message = "真实姓名长度不能超过50位")
    private String realName;

    @Size(max = 30, message = "证件号码长度不能超过30位")
    private String idCardNo;
}
