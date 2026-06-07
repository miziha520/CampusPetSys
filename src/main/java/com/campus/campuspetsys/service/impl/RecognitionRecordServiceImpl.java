package com.campus.campuspetsys.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.campuspetsys.entity.RecognitionRecord;
import com.campus.campuspetsys.mapper.RecognitionRecordMapper;
import com.campus.campuspetsys.service.RecognitionRecordService;
import org.springframework.stereotype.Service;

@Service
public class RecognitionRecordServiceImpl extends ServiceImpl<RecognitionRecordMapper, RecognitionRecord>
        implements RecognitionRecordService {
}
