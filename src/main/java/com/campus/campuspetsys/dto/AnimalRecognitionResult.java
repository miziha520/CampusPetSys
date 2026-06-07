package com.campus.campuspetsys.dto;

import com.campus.campuspetsys.entity.AnimalArchive;
import lombok.Data;

@Data
public class AnimalRecognitionResult {
    private Boolean matched;
    private AnimalArchive animal;
    private String imageUrl;
    private Boolean cloudEnabled;
    private String cloudProvider;
    private String cloudAnimalName;
    private Double cloudScore;
    private String message;
}
