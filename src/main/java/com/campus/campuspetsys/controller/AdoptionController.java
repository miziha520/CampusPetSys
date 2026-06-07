package com.campus.campuspetsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.campuspetsys.constant.AnimalStatus;
import com.campus.campuspetsys.constant.ApplicationStatus;
import com.campus.campuspetsys.dto.AdoptionApplicationDto;
import com.campus.campuspetsys.entity.AdoptionApplication;
import com.campus.campuspetsys.entity.AnimalArchive;
import com.campus.campuspetsys.service.AdoptionApplicationService;
import com.campus.campuspetsys.service.AnimalArchiveService;
import com.campus.campuspetsys.utils.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/adoption")
public class AdoptionController {
    @Autowired
    private AdoptionApplicationService adoptionService;

    @Autowired
    private AnimalArchiveService animalService;

    @PostMapping("/apply")
    public Result<?> apply(@RequestBody AdoptionApplication app,
                           @RequestAttribute(required = false) Long userId) {
        if (userId == null) {
            return Result.error(401, "\u7528\u6237\u672a\u767b\u5f55");
        }
        AnimalArchive animal = animalService.getById(app.getAnimalId());
        if (animal == null || !AnimalStatus.ON_CAMPUS.equals(animal.getStatus())) {
            return Result.error(400, "\u8be5\u52a8\u7269\u4e0d\u53ef\u9886\u517b");
        }

        long duplicateCount = adoptionService.count(new LambdaQueryWrapper<AdoptionApplication>()
                .eq(AdoptionApplication::getApplicantId, userId)
                .eq(AdoptionApplication::getAnimalId, app.getAnimalId())
                .in(AdoptionApplication::getStatus, ApplicationStatus.PENDING, ApplicationStatus.APPROVED));
        if (duplicateCount > 0) {
            return Result.error(400, "\u4f60\u5df2\u5bf9\u8be5\u52a8\u7269\u63d0\u4ea4\u8fc7\u9886\u517b\u7533\u8bf7\uff0c\u8bf7\u52ff\u91cd\u590d\u63d0\u4ea4");
        }

        app.setApplicantId(userId);
        app.setStatus(ApplicationStatus.PENDING);
        app.setApplyTime(LocalDateTime.now());
        adoptionService.save(app);
        return Result.success("\u7533\u8bf7\u5df2\u63d0\u4ea4");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/list")
    public Result<Page<AdoptionApplicationDto>> list(@RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "10") Integer size,
                                                     @RequestParam(required = false) String status) {
        Page<AdoptionApplication> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AdoptionApplication> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(AdoptionApplication::getStatus, status);
        }
        wrapper.orderByDesc(AdoptionApplication::getApplyTime);
        Page<AdoptionApplication> result = adoptionService.page(pageParam, wrapper);
        return Result.success(toDtoPage(result));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(rollbackFor = Exception.class)
    @PutMapping("/review")
    public Result<?> review(@RequestParam Long id,
                            @RequestParam String status,
                            @RequestParam(required = false) String remark) {
        if (!ApplicationStatus.APPROVED.equals(status) && !ApplicationStatus.REJECTED.equals(status)) {
            return Result.error(400, "\u5ba1\u6838\u72b6\u6001\u53ea\u80fd\u662f approved \u6216 rejected");
        }

        AdoptionApplication app = adoptionService.getById(id);
        if (app == null) {
            return Result.error(404, "\u7533\u8bf7\u4e0d\u5b58\u5728");
        }
        if (!ApplicationStatus.PENDING.equals(app.getStatus())) {
            return Result.error(400, "\u8be5\u7533\u8bf7\u5df2\u5ba1\u6838\uff0c\u4e0d\u80fd\u91cd\u590d\u64cd\u4f5c");
        }

        app.setStatus(status);
        app.setReviewRemark(remark);
        app.setReviewTime(LocalDateTime.now());
        adoptionService.updateById(app);

        if (ApplicationStatus.APPROVED.equals(status)) {
            AnimalArchive animal = animalService.getById(app.getAnimalId());
            if (animal == null) {
                return Result.error(404, "\u52a8\u7269\u4e0d\u5b58\u5728");
            }
            if (!AnimalStatus.ON_CAMPUS.equals(animal.getStatus())) {
                return Result.error(400, "\u8be5\u52a8\u7269\u5df2\u4e0d\u53ef\u9886\u517b");
            }
            animal.setStatus(AnimalStatus.ADOPTED);
            animalService.updateById(animal);
        }
        return Result.success("\u5ba1\u6838\u5b8c\u6210");
    }

    @GetMapping("/my")
    public Result<List<AdoptionApplicationDto>> myApplications(@RequestAttribute(required = false) Long userId) {
        if (userId == null) {
            return Result.error(401, "\u7528\u6237\u672a\u767b\u5f55");
        }
        LambdaQueryWrapper<AdoptionApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdoptionApplication::getApplicantId, userId)
                .orderByDesc(AdoptionApplication::getApplyTime);
        List<AdoptionApplication> applications = adoptionService.list(wrapper);
        return Result.success(toDtos(applications));
    }

    private Page<AdoptionApplicationDto> toDtoPage(Page<AdoptionApplication> source) {
        Page<AdoptionApplicationDto> target = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        target.setRecords(toDtos(source.getRecords()));
        return target;
    }

    private List<AdoptionApplicationDto> toDtos(List<AdoptionApplication> applications) {
        if (applications == null || applications.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, AnimalArchive> animalMap = animalService.listByIds(applications.stream()
                        .map(AdoptionApplication::getAnimalId)
                        .filter(id -> id != null)
                        .distinct()
                        .toList())
                .stream()
                .collect(Collectors.toMap(AnimalArchive::getId, Function.identity()));

        return applications.stream()
                .map(app -> toDto(app, animalMap.get(app.getAnimalId())))
                .toList();
    }

    private AdoptionApplicationDto toDto(AdoptionApplication app, AnimalArchive animal) {
        AdoptionApplicationDto dto = new AdoptionApplicationDto();
        BeanUtils.copyProperties(app, dto);
        dto.setAnimalName(animal == null ? "\u672a\u77e5\u52a8\u7269" : animal.getName());
        return dto;
    }
}
