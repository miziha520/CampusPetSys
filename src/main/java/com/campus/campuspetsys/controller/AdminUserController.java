package com.campus.campuspetsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.campuspetsys.dto.AdminResetPasswordDto;
import com.campus.campuspetsys.dto.RealNameReviewDto;
import com.campus.campuspetsys.dto.UserProfileDto;
import com.campus.campuspetsys.entity.User;
import com.campus.campuspetsys.service.UserService;
import com.campus.campuspetsys.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public Result<Page<UserProfileDto>> list(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String role,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String realNameStatus) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(query -> query
                    .like(User::getUsername, keyword)
                    .or()
                    .like(User::getNickname, keyword)
                    .or()
                    .like(User::getPhone, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        if (StringUtils.hasText(realNameStatus)) {
            wrapper.eq(User::getRealNameStatus, realNameStatus);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> userPage = userService.page(new Page<>(page, size), wrapper);
        Page<UserProfileDto> dtoPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        dtoPage.setRecords(userPage.getRecords().stream().map(this::toProfileDto).toList());
        return Result.success(dtoPage);
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@PathVariable Long id,
                                       @RequestParam Integer status,
                                       HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("userId");
        if (id.equals(currentUserId)) {
            return Result.error(400, "不能禁用当前登录账号");
        }
        User user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setStatus(status == 1 ? 1 : 0);
        userService.updateById(user);
        return Result.success("状态已更新");
    }

    @PutMapping("/{id}/password")
    public Result<String> resetPassword(@PathVariable Long id,
                                        @Valid @RequestBody AdminResetPasswordDto dto) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userService.updateById(user);
        return Result.success("密码已重置");
    }

    @PutMapping("/{id}/real-name")
    public Result<String> reviewRealName(@PathVariable Long id,
                                         @Valid @RequestBody RealNameReviewDto dto) {
        if (!"approved".equals(dto.getStatus()) && !"rejected".equals(dto.getStatus())) {
            return Result.error(400, "审核状态只能是 approved 或 rejected");
        }
        User user = userService.getById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        if (!Boolean.TRUE.equals(user.getRealNameAuth()) || !StringUtils.hasText(user.getRealName())) {
            return Result.error(400, "用户未提交实名信息");
        }
        user.setRealNameStatus(dto.getStatus());
        user.setRealNameReviewRemark(dto.getRemark());
        userService.updateById(user);
        return Result.success("实名审核已处理");
    }

    private UserProfileDto toProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }
}
