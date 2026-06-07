package com.campus.campuspetsys.dto;

import lombok.Data;

@Data
public class CloudRecognitionResult {
    private boolean enabled;
    private boolean success;
    private String provider;
    private String animalName;
    private Double score;
    private String message;

    public static CloudRecognitionResult disabled(String provider) {
        CloudRecognitionResult result = new CloudRecognitionResult();
        result.setEnabled(false);
        result.setSuccess(false);
        result.setProvider(provider);
        result.setMessage("第三方云识别未启用");
        return result;
    }
}
