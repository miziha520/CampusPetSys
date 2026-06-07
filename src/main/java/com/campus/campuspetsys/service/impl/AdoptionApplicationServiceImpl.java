package com.campus.campuspetsys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.campuspetsys.entity.AdoptionApplication;
import com.campus.campuspetsys.mapper.AdoptionApplicationMapper;
import com.campus.campuspetsys.service.AdoptionApplicationService;
import org.springframework.stereotype.Service;

@Service
public class AdoptionApplicationServiceImpl extends ServiceImpl<AdoptionApplicationMapper, AdoptionApplication> implements AdoptionApplicationService {
}