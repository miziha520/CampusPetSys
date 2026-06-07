package com.campus.campuspetsys.service.impl;

import com.campus.campuspetsys.dto.CloudRecognitionResult;
import com.campus.campuspetsys.service.CloudAnimalRecognitionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.Base64;

@Service
public class BaiduCloudAnimalRecognitionServiceImpl implements CloudAnimalRecognitionService {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${cloud-recognition.enabled:false}")
    private boolean enabled;

    @Value("${cloud-recognition.provider:baidu}")
    private String provider;

    @Value("${cloud-recognition.baidu.api-key:}")
    private String apiKey;

    @Value("${cloud-recognition.baidu.secret-key:}")
    private String secretKey;

    @Value("${cloud-recognition.baidu.token-url:https://aip.baidubce.com/oauth/2.0/token}")
    private String tokenUrl;

    @Value("${cloud-recognition.baidu.animal-url:https://aip.baidubce.com/rest/2.0/image-classify/v1/animal}")
    private String animalUrl;

    private volatile String accessToken;
    private volatile Instant accessTokenExpiresAt = Instant.EPOCH;

    public BaiduCloudAnimalRecognitionServiceImpl(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    @Override
    public CloudRecognitionResult recognize(MultipartFile file) throws IOException {
        if (!enabled) {
            return CloudRecognitionResult.disabled(provider);
        }
        if (!"baidu".equalsIgnoreCase(provider)) {
            throw new IllegalStateException("不支持的云识别厂商: " + provider);
        }
        validateCredential();

        String imageBase64 = Base64.getEncoder().encodeToString(file.getBytes());
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("image", imageBase64);

        String response = restClient.post()
                .uri(animalUrl + "?access_token=" + getAccessToken())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .body(String.class);

        return parseAnimalResponse(response);
    }

    private void validateCredential() {
        if (apiKey == null || apiKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("百度云识别 API Key 或 Secret Key 未配置");
        }
    }

    private String getAccessToken() throws IOException {
        if (accessToken != null && Instant.now().isBefore(accessTokenExpiresAt.minusSeconds(60))) {
            return accessToken;
        }

        synchronized (this) {
            if (accessToken != null && Instant.now().isBefore(accessTokenExpiresAt.minusSeconds(60))) {
                return accessToken;
            }

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "client_credentials");
            body.add("client_id", apiKey);
            body.add("client_secret", secretKey);

            String response = restClient.post()
                    .uri(tokenUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            if (root.has("error")) {
                throw new IllegalStateException(root.path("error_description").asText("百度 access_token 获取失败"));
            }

            accessToken = root.path("access_token").asText();
            long expiresIn = root.path("expires_in").asLong(2592000);
            accessTokenExpiresAt = Instant.now().plusSeconds(expiresIn);
            return accessToken;
        }
    }

    private CloudRecognitionResult parseAnimalResponse(String response) throws IOException {
        JsonNode root = objectMapper.readTree(response);
        if (root.has("error_code")) {
            String errorMessage = root.path("error_msg").asText("百度动物识别接口调用失败");
            throw new IllegalStateException(errorMessage);
        }

        CloudRecognitionResult result = new CloudRecognitionResult();
        result.setEnabled(true);
        result.setProvider("baidu");
        JsonNode items = root.path("result");
        if (!items.isArray() || items.isEmpty()) {
            result.setSuccess(false);
            result.setMessage("云识别未返回动物结果");
            return result;
        }

        JsonNode top = items.get(0);
        result.setSuccess(true);
        result.setAnimalName(top.path("name").asText(""));
        result.setScore(parseScore(top.path("score")));
        result.setMessage("云识别成功");
        return result;
    }

    private Double parseScore(JsonNode scoreNode) {
        if (scoreNode == null || scoreNode.isMissingNode() || scoreNode.isNull()) {
            return null;
        }
        if (scoreNode.isNumber()) {
            return scoreNode.asDouble();
        }
        String scoreText = scoreNode.asText();
        if (scoreText == null || scoreText.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(scoreText);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
