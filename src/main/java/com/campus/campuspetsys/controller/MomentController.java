package com.campus.campuspetsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.campuspetsys.dto.MomentDto;
import com.campus.campuspetsys.dto.TrajectoryPointDto;
import com.campus.campuspetsys.entity.Moment;
import com.campus.campuspetsys.service.AnimalArchiveService;
import com.campus.campuspetsys.service.MomentService;
import com.campus.campuspetsys.utils.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/moment")
public class MomentController {
    @Autowired
    private MomentService momentService;

    @Autowired
    private AnimalArchiveService animalService;

    @PostMapping("/add")
    public Result<?> add(@Valid @RequestBody MomentDto dto,
                         @RequestAttribute(required = false) Long userId) {
        if (userId == null) {
            return Result.error(401, "\u7528\u6237\u672a\u767b\u5f55");
        }
        if (animalService.getById(dto.getAnimalId()) == null) {
            return Result.error(404, "\u52a8\u7269\u6863\u6848\u4e0d\u5b58\u5728");
        }
        Moment moment = new Moment();
        moment.setAnimalId(dto.getAnimalId());
        moment.setUserId(userId);
        moment.setContent(dto.getContent());
        moment.setImages(dto.getImages());
        moment.setLocation(dto.getLocation());
        moment.setLikeCount(0);
        momentService.save(moment);
        return Result.success("\u53d1\u5e03\u6210\u529f");
    }

    @GetMapping("/list/{animalId}")
    public Result<Page<Moment>> list(@PathVariable Long animalId,
                                     @RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "10") Integer size) {
        Page<Moment> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Moment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Moment::getAnimalId, animalId).orderByDesc(Moment::getCreateTime);
        return Result.success(momentService.page(pageParam, wrapper));
    }

    @GetMapping("/trajectory/{animalId}")
    public Result<List<TrajectoryPointDto>> trajectory(@PathVariable Long animalId) {
        LambdaQueryWrapper<Moment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Moment::getAnimalId, animalId)
                .isNotNull(Moment::getLocation)
                .ne(Moment::getLocation, "")
                .orderByAsc(Moment::getCreateTime);

        List<TrajectoryPointDto> points = momentService.list(wrapper).stream()
                .map(this::toTrajectoryPoint)
                .toList();
        return Result.success(points);
    }

    private TrajectoryPointDto toTrajectoryPoint(Moment moment) {
        TrajectoryPointDto point = new TrajectoryPointDto();
        point.setMomentId(moment.getId());
        point.setAnimalId(moment.getAnimalId());
        point.setLocation(moment.getLocation());
        point.setCreateTime(moment.getCreateTime());
        point.setImages(moment.getImages());
        point.setContent(moment.getContent());
        return point;
    }
}
