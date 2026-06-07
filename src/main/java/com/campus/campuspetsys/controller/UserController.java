package com.campus.campuspetsys.controller;

import com.campus.campuspetsys.dto.ChangePasswordDto;
import com.campus.campuspetsys.dto.UpdateUserProfileDto;
import com.campus.campuspetsys.dto.UserProfileDto;
import com.campus.campuspetsys.dto.UserProfileUpdateResult;
import com.campus.campuspetsys.entity.User;
import com.campus.campuspetsys.service.UserService;
import com.campus.campuspetsys.utils.JwtUtil;
import com.campus.campuspetsys.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/profile")
    public Result<UserProfileDto> profile(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return Result.success(toProfileDto(user));
    }

    @PutMapping("/profile")
    public Result<UserProfileUpdateResult> updateProfile(@Valid @RequestBody UpdateUserProfileDto dto,
                                                         HttpServletRequest request) {
        User user = getCurrentUser(request);
        String oldUsername = user.getUsername();
        String oldRealName = user.getRealName();
        String oldIdCardNo = user.getIdCardNo();

        User sameUsernameUser = userService.findByUsername(dto.getUsername());
        if (sameUsernameUser != null && !sameUsernameUser.getId().equals(user.getId())) {
            return Result.error(400, "用户名已存在");
        }

        user.setUsername(dto.getUsername());
        user.setNickname(trimToNull(dto.getNickname()));
        user.setAvatar(trimToNull(dto.getAvatar()));
        user.setPhone(trimToNull(dto.getPhone()));
        user.setRealNameAuth(Boolean.TRUE.equals(dto.getRealNameAuth()));
        if (Boolean.TRUE.equals(user.getRealNameAuth())) {
            if (!StringUtils.hasText(dto.getRealName()) || !StringUtils.hasText(dto.getIdCardNo())) {
                return Result.error(400, "请填写真实姓名和证件号码");
            }
            user.setRealName(trimToNull(dto.getRealName()));
            user.setIdCardNo(trimToNull(dto.getIdCardNo()));
            if (!"approved".equals(user.getRealNameStatus())
                    || !user.getRealName().equals(oldRealName)
                    || !user.getIdCardNo().equals(oldIdCardNo)) {
                user.setRealNameStatus("pending");
                user.setRealNameReviewRemark(null);
            }
        } else {
            user.setRealName(null);
            user.setIdCardNo(null);
            user.setRealNameStatus(null);
            user.setRealNameReviewRemark(null);
        }

        userService.updateById(user);

        UserProfileUpdateResult result = new UserProfileUpdateResult();
        result.setProfile(toProfileDto(user));
        if (!oldUsername.equals(user.getUsername())) {
            result.setToken(jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole()));
        }
        return Result.success(result);
    }

    @PutMapping("/password")
    public Result<String> changePassword(@Valid @RequestBody ChangePasswordDto dto,
                                         HttpServletRequest request) {
        User user = getCurrentUser(request);
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            return Result.error(400, "原密码不正确");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userService.updateById(user);
        return Result.success("密码修改成功");
    }

    private User getCurrentUser(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalArgumentException("无法获取当前用户");
        }
        User user = userService.getById((Long) userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return user;
    }

    private UserProfileDto toProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
