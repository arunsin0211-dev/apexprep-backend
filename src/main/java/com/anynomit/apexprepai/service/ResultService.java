package com.anynomit.apexprepai.service;

import com.anynomit.apexprepai.dto.response.QueReview;

import java.util.List;

public interface ResultService {
    List<QueReview> getQuestionReview(String testId);
}
