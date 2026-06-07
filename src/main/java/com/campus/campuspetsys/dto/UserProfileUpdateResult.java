package com.campus.campuspetsys.dto;

import lombok.Data;

@Data
public class UserProfileUpdateResult {
    private UserProfileDto profile;
    private String token;
}
