package com.campus.campuspetsys.dto;

import lombok.Data;

@Data
public class UserProfileDto {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String phone;
    private String role;
    private Boolean realNameAuth;
    private String realName;
    private String idCardNo;
    private String realNameStatus;
    private String realNameReviewRemark;
    private Integer status;
}
