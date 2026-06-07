package com.campus.campuspetsys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.campuspetsys.entity.AnimalArchive;
import com.campus.campuspetsys.mapper.AnimalArchiveMapper;
import com.campus.campuspetsys.service.AnimalArchiveService;
import org.springframework.stereotype.Service;

@Service
public class AnimalArchiveServiceImpl extends ServiceImpl<AnimalArchiveMapper, AnimalArchive> implements AnimalArchiveService {
}