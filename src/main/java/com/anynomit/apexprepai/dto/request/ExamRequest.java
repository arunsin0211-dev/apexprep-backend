package com.anynomit.apexprepai.dto.request;

import lombok.Data;

import java.io.Serializable;


@Data
public class ExamRequest implements Serializable {

    private String name;
    private String fullName;

    private String secretCode;

    private String color;
    private int totalQuestions;
    private int duration; // in minutes
    private int totalMarks;
    private int correctMarks;
    private double negativeMarks;

    public void setSecretCode(String secretCode) {
        this.secretCode = secretCode.toUpperCase();
    }

}
