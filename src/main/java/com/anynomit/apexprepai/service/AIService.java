package com.anynomit.apexprepai.service;

import com.anynomit.apexprepai.dto.request.QuestionReq;

import java.util.List;

public interface AIService {


    List<QuestionReq> generateQuestion(String examName, String subjectName, String difficulty, int totalQuestion, String testId);
}
