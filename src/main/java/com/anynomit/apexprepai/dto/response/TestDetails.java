package com.anynomit.apexprepai.dto.response;

import lombok.Data;
import org.springframework.cache.annotation.Cacheable;

import java.io.Serializable;

@Data
@Cacheable
public class TestDetails implements Serializable {

    private String testId;
    private String examName;
    private String subjectName;
    private int totalQuestions;
    private int totalMarks;
    private int correctMarks;
    private double negativeMark;
    private int durationInMin;
}
