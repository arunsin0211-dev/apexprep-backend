package com.anynomit.apexprepai.dto.response;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ExamResponse implements Serializable {

    private UUID id;

    private String name;
    private String fullName;
    private int iconIdx;
    private String color;
    private int totalQuestions;
    private int duration; // in minutes
    private int totalMarks;
    private int correctMarks;
    private double negativeMarks;

    private List<SubjectDTO> subjectsName = new ArrayList<>();

}
