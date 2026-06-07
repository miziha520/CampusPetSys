package com.campus.campuspetsys.service;

import com.campus.campuspetsys.dto.CloudRecognitionResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface CloudAnimalRecognitionService {
    CloudRecognitionResult recognize(MultipartFile file) throws IOException;
}
