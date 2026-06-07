package com.campus.campuspetsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.campuspetsys.entity.RecognitionRecord;
import com.campus.campuspetsys.service.RecognitionRecordService;
import com.campus.campuspetsys.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recognition")
public class RecognitionRecordController {

    @Autowired
    private RecognitionRecordService recognitionRecordService;

    @GetMapping("/list")
    public Result<Page<RecognitionRecord>> list(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) Long animalId,
                                                @RequestParam(required = false) String sourceType,
                                                @RequestAttribute(required = false) Long userId) {
        LambdaQueryWrapper<RecognitionRecord> wrapper = new LambdaQueryWrapper<>();
        if (!isAdmin()) {
            wrapper.eq(RecognitionRecord::getUserId, userId);
        }
        if (animalId != null) {
            wrapper.eq(RecognitionRecord::getAnimalId, animalId);
        }
        if (sourceType != null && !sourceType.isBlank()) {
            wrapper.eq(RecognitionRecord::getSourceType, sourceType);
        }
        wrapper.orderByDesc(RecognitionRecord::getCreateTime);
        return Result.success(recognitionRecordService.page(new Page<>(page, size), wrapper));
    }

    private boolean isAdmin() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
