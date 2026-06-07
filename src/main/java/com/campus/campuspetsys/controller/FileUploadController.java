package com.campus.campuspetsys.controller;

import com.campus.campuspetsys.utils.FileUploadUtil;
import com.campus.campuspetsys.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Autowired
    private FileUploadUtil fileUploadUtil;

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file,
                                      @RequestParam(defaultValue = "common") String module) {
        try {
            if (file.isEmpty()) {
                return Result.error(400, "\u8bf7\u9009\u62e9\u8981\u4e0a\u4f20\u7684\u56fe\u7247");
            }
            String url = fileUploadUtil.upload(file, module);
            return Result.success(url);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "\u6587\u4ef6\u4e0a\u4f20\u5931\u8d25");
        }
    }
}
