package com.campus.campuspetsys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.campuspetsys.entity.Moment;
import com.campus.campuspetsys.mapper.MomentMapper;
import com.campus.campuspetsys.service.MomentService;
import org.springframework.stereotype.Service;

@Service
public class MomentServiceImpl extends ServiceImpl<MomentMapper, Moment> implements MomentService {
}