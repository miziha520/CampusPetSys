package com.campus.campuspetsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.campuspetsys.constant.AnimalStatus;
import com.campus.campuspetsys.dto.AnimalDto;
import com.campus.campuspetsys.dto.AnimalRecognitionResult;
import com.campus.campuspetsys.dto.CloudRecognitionResult;
import com.campus.campuspetsys.entity.AnimalArchive;
import com.campus.campuspetsys.entity.Moment;
import com.campus.campuspetsys.entity.RecognitionRecord;
import com.campus.campuspetsys.service.AnimalArchiveService;
import com.campus.campuspetsys.service.CloudAnimalRecognitionService;
import com.campus.campuspetsys.service.MomentService;
import com.campus.campuspetsys.service.RecognitionRecordService;
import com.campus.campuspetsys.utils.FileUploadUtil;
import com.campus.campuspetsys.utils.Result;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/animal")
public class AnimalController {
    @Autowired
    private AnimalArchiveService animalService;

    @Autowired
    private MomentService momentService;

    @Autowired
    private RecognitionRecordService recognitionRecordService;

    @Autowired
    private FileUploadUtil fileUploadUtil;

    @Autowired
    private CloudAnimalRecognitionService cloudAnimalRecognitionService;

    @Autowired
    private RestClient.Builder restClientBuilder;

    @GetMapping("/list")
    public Result<Page<AnimalArchive>> list(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size,
                                            @RequestParam(required = false) String species,
                                            @RequestParam(required = false) String status) {
        Page<AnimalArchive> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<AnimalArchive> wrapper = new LambdaQueryWrapper<>();
        if (species != null) wrapper.eq(AnimalArchive::getSpecies, species);
        if (status != null) wrapper.eq(AnimalArchive::getStatus, status);
        wrapper.orderByDesc(AnimalArchive::getCreateTime);
        return Result.success(animalService.page(pageParam, wrapper));
    }

    @GetMapping("/{id}")
    public Result<AnimalArchive> detail(@PathVariable Long id) {
        return Result.success(animalService.getById(id));
    }

    @Transactional(rollbackFor = Exception.class)
    @PostMapping(value = "/recognize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<AnimalRecognitionResult> recognize(@RequestPart("file") MultipartFile file,
                                                     @RequestParam String species,
                                                     @RequestParam(required = false) String name,
                                                     @RequestParam(required = false) String location,
                                                     @RequestParam(required = false) String description,
                                                     @RequestAttribute(required = false) Long userId) throws IOException {
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        if (file.isEmpty()) {
            return Result.error(400, "请上传动物图片");
        }
        if (!isImageFile(file)) {
            return Result.error(400, "只支持上传图片文件");
        }
        if (species == null || species.isBlank()) {
            return Result.error(400, "动物种类不能为空");
        }

        CloudRecognitionResult cloudResult = cloudAnimalRecognitionService.recognize(file);
        String featureVector = fileUploadUtil.calculateSha256(file);
        String imageUrl = fileUploadUtil.upload(file, "animal");

        AnimalRecognitionResult result = new AnimalRecognitionResult();
        result.setImageUrl(imageUrl);
        applyCloudResult(result, cloudResult);

        List<AnimalArchive> matchedAnimals = animalService.list(new LambdaQueryWrapper<AnimalArchive>()
                .eq(AnimalArchive::getFeatureVector, featureVector)
                .last("LIMIT 1"));
        AnimalArchive matchedAnimal = matchedAnimals.isEmpty() ? null : matchedAnimals.get(0);
        if (matchedAnimal != null) {
            updateSpeciesFromCloudIfNeeded(matchedAnimal, cloudResult);
            result.setMatched(true);
            result.setAnimal(matchedAnimal);
            result.setMessage("已匹配到已有动物档案");
            saveDiscoveryMoment(matchedAnimal.getId(), userId, imageUrl, location, true);
            saveRecognitionRecord(matchedAnimal.getId(), userId, "quick", imageUrl, true, cloudResult, result.getMessage());
            return Result.success(result);
        }

        AnimalArchive animal = new AnimalArchive();
        animal.setName(resolveAnimalName(name));
        animal.setSpecies(resolveSpecies(species, cloudResult));
        animal.setFirstFoundTime(LocalDateTime.now());
        animal.setFirstLocation(location);
        animal.setStatus(AnimalStatus.ON_CAMPUS);
        animal.setCoverImgUrl(imageUrl);
        animal.setFeatureVector(featureVector);
        animal.setDescription(resolveDescription(description, cloudResult));
        animalService.save(animal);

        saveDiscoveryMoment(animal.getId(), userId, imageUrl, location, false);

        result.setMatched(false);
        result.setAnimal(animal);
        result.setMessage("未匹配到已有动物，已创建新档案");
        saveRecognitionRecord(animal.getId(), userId, "quick", imageUrl, false, cloudResult, result.getMessage());
        return Result.success(result);
    }

    @Transactional(rollbackFor = Exception.class)
    @PostMapping(value = "/{id}/recognize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<AnimalRecognitionResult> recognizeExisting(@PathVariable Long id,
                                                             @RequestPart("file") MultipartFile file,
                                                             @RequestParam(required = false, defaultValue = "true") Boolean updateCover,
                                                             @RequestAttribute(required = false) Long userId) throws IOException {
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        if (file.isEmpty()) {
            return Result.error(400, "请上传动物图片");
        }
        if (!isImageFile(file)) {
            return Result.error(400, "只支持上传图片文件");
        }

        AnimalArchive animal = animalService.getById(id);
        if (animal == null) {
            return Result.error(404, "动物档案不存在");
        }

        CloudRecognitionResult cloudResult = cloudAnimalRecognitionService.recognize(file);
        String featureVector = fileUploadUtil.calculateSha256(file);
        String imageUrl = fileUploadUtil.upload(file, "animal");

        if (cloudResult.isSuccess() && cloudResult.getAnimalName() != null && !cloudResult.getAnimalName().isBlank()) {
            animal.setSpecies(cloudResult.getAnimalName());
            if (animal.getDescription() == null || animal.getDescription().isBlank()) {
                animal.setDescription(resolveDescription(null, cloudResult));
            }
        }
        if (Boolean.TRUE.equals(updateCover)) {
            animal.setCoverImgUrl(imageUrl);
        }
        animal.setFeatureVector(featureVector);
        animalService.updateById(animal);

        saveDiscoveryMoment(animal.getId(), userId, imageUrl, animal.getFirstLocation(), true);

        AnimalRecognitionResult result = new AnimalRecognitionResult();
        result.setMatched(true);
        result.setAnimal(animal);
        result.setImageUrl(imageUrl);
        applyCloudResult(result, cloudResult);
        result.setMessage("已更新当前动物档案的识别信息");
        saveRecognitionRecord(animal.getId(), userId, "archive_upload", imageUrl, true, cloudResult, result.getMessage());
        return Result.success(result);
    }

    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/{id}/recognize-cover")
    public Result<AnimalRecognitionResult> recognizeExistingCover(@PathVariable Long id,
                                                                  @RequestAttribute(required = false) Long userId) throws IOException {
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }

        AnimalArchive animal = animalService.getById(id);
        if (animal == null) {
            return Result.error(404, "动物档案不存在");
        }
        if (animal.getCoverImgUrl() == null || animal.getCoverImgUrl().isBlank()) {
            return Result.error(400, "该动物暂无封面图片");
        }

        byte[] imageBytes = downloadCoverImageBytes(animal.getCoverImgUrl());
        MultipartFile file = new ByteArrayMultipartFile(imageBytes, "cover-" + id + ".jpg", "image/jpeg");

        CloudRecognitionResult cloudResult = cloudAnimalRecognitionService.recognize(file);
        String featureVector = fileUploadUtil.calculateSha256(file);
        animal.setFeatureVector(featureVector);
        updateSpeciesFromCloudIfNeeded(animal, cloudResult);
        animalService.updateById(animal);

        saveDiscoveryMoment(animal.getId(), userId, animal.getCoverImgUrl(), animal.getFirstLocation(), true);

        AnimalRecognitionResult result = new AnimalRecognitionResult();
        result.setMatched(true);
        result.setAnimal(animal);
        result.setImageUrl(animal.getCoverImgUrl());
        applyCloudResult(result, cloudResult);
        result.setMessage("已使用当前封面完成识别更新");
        saveRecognitionRecord(animal.getId(), userId, "cover", animal.getCoverImgUrl(), true, cloudResult, result.getMessage());
        return Result.success(result);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public Result<?> add(@Valid @RequestBody AnimalDto dto) {
        AnimalArchive animal = new AnimalArchive();
        BeanUtils.copyProperties(dto, animal);
        animal.setFirstFoundTime(LocalDateTime.now());
        if (animal.getStatus() == null || animal.getStatus().isBlank()) {
            animal.setStatus(AnimalStatus.ON_CAMPUS);
        }
        animalService.save(animal);
        return Result.success(animal.getId());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update")
    public Result<?> update(@RequestBody AnimalArchive animal) {
        animalService.updateById(animal);
        return Result.success("更新成功");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        animalService.removeById(id);
        return Result.success("删除成功");
    }

    private String resolveAnimalName(String name) {
        if (name != null && !name.isBlank()) {
            return name;
        }
        return "未命名动物";
    }

    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && contentType.startsWith("image/");
    }

    private void applyCloudResult(AnimalRecognitionResult result, CloudRecognitionResult cloudResult) {
        result.setCloudEnabled(cloudResult.isEnabled());
        result.setCloudProvider(cloudResult.getProvider());
        result.setCloudAnimalName(cloudResult.getAnimalName());
        result.setCloudScore(cloudResult.getScore());
    }

    private String resolveDescription(String description, CloudRecognitionResult cloudResult) {
        if (description != null && !description.isBlank()) {
            return description;
        }
        if (cloudResult.isSuccess() && cloudResult.getAnimalName() != null && !cloudResult.getAnimalName().isBlank()) {
            return "云识别结果：" + cloudResult.getAnimalName();
        }
        return description;
    }

    private String resolveSpecies(String requestedSpecies, CloudRecognitionResult cloudResult) {
        if (cloudResult.isSuccess() && cloudResult.getAnimalName() != null && !cloudResult.getAnimalName().isBlank()) {
            return cloudResult.getAnimalName();
        }
        return requestedSpecies;
    }

    private void updateSpeciesFromCloudIfNeeded(AnimalArchive animal, CloudRecognitionResult cloudResult) {
        if (!cloudResult.isSuccess() || cloudResult.getAnimalName() == null || cloudResult.getAnimalName().isBlank()) {
            return;
        }
        String currentSpecies = animal.getSpecies();
        String cloudSpecies = cloudResult.getAnimalName();
        if (cloudSpecies.equals(currentSpecies)) {
            return;
        }
        if (currentSpecies == null || currentSpecies.isBlank() || "猫".equals(currentSpecies) || "狗".equals(currentSpecies)) {
            animal.setSpecies(cloudSpecies);
            animalService.updateById(animal);
        }
    }

    private byte[] downloadCoverImageBytes(String coverImgUrl) throws IOException {
        String cleanPath = coverImgUrl.startsWith("/") ? coverImgUrl.substring(1) : coverImgUrl;
        URI uri = URI.create("http://localhost:8080/" + cleanPath);
        byte[] content = restClientBuilder.build()
                .get()
                .uri(uri)
                .retrieve()
                .body(byte[].class);
        if (content == null || content.length == 0) {
            throw new IllegalStateException("封面图片下载失败");
        }
        return content;
    }

    private void saveDiscoveryMoment(Long animalId, Long userId, String imageUrl, String location, boolean matched) {
        Moment moment = new Moment();
        moment.setAnimalId(animalId);
        moment.setUserId(userId);
        moment.setContent(matched ? "随手拍记录：发现已建档动物" : "随手拍记录：发现新动物");
        moment.setImages("[\"" + imageUrl + "\"]");
        moment.setLocation(location);
        moment.setLikeCount(0);
        momentService.save(moment);
    }

    private void saveRecognitionRecord(Long animalId,
                                       Long userId,
                                       String sourceType,
                                       String imageUrl,
                                       boolean matched,
                                       CloudRecognitionResult cloudResult,
                                       String message) {
        RecognitionRecord record = new RecognitionRecord();
        record.setAnimalId(animalId);
        record.setUserId(userId);
        record.setSourceType(sourceType);
        record.setImageUrl(imageUrl);
        record.setMatched(matched);
        record.setCloudEnabled(cloudResult.isEnabled());
        record.setCloudProvider(cloudResult.getProvider());
        record.setCloudAnimalName(cloudResult.getAnimalName());
        record.setCloudScore(cloudResult.getScore());
        record.setResultMessage(message);
        record.setCreateTime(LocalDateTime.now());
        recognitionRecordService.save(record);
    }
}
