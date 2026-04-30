package com.anynomit.apexprepai.dto.response;

import lombok.Data;

@Data
public class Result {
    private String testId;
    private double score;
    private int attemptedQue;
    private int correctQue;
    private long timeLeft;
}
