package com.campus.campuspetsys.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.campuspetsys.entity.CatHouse;
import com.campus.campuspetsys.service.CatHouseService;
import com.campus.campuspetsys.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/house")
public class CatHouseController {
    @Autowired
    private CatHouseService catHouseService;

    @GetMapping("/list")
    public Result<Page<CatHouse>> list(@RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(catHouseService.page(new Page<>(page, size)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public Result<?> add(@RequestBody CatHouse house) {
        catHouseService.save(house);
        return Result.success("\u6dfb\u52a0\u6210\u529f");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update")
    public Result<?> update(@RequestBody CatHouse house) {
        catHouseService.updateById(house);
        return Result.success("\u66f4\u65b0\u6210\u529f");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        catHouseService.removeById(id);
        return Result.success("\u5220\u9664\u6210\u529f");
    }
}
