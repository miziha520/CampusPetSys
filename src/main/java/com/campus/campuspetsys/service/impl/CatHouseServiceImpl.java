package com.campus.campuspetsys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.campuspetsys.entity.CatHouse;
import com.campus.campuspetsys.mapper.CatHouseMapper;
import com.campus.campuspetsys.service.CatHouseService;
import org.springframework.stereotype.Service;

@Service
public class CatHouseServiceImpl extends ServiceImpl<CatHouseMapper, CatHouse> implements CatHouseService {
}