package com.anynomit.apexprepai.service;

import com.anynomit.apexprepai.dto.request.QuestionReq;
import com.anynomit.apexprepai.enums.Difficulty;

import java.util.List;
import java.util.UUID;

public interface QuestionService {

    void addQuestions(List<QuestionReq> questionList, UUID examId, UUID subjectId, Difficulty difficulty);

    List<QuestionReq> fetchDBQuestions(UUID examId, UUID subjectId, Difficulty difficulty, int questionSize);

    List<QuestionReq> fetchDBQuestions(UUID examId, Difficulty difficulty, int questionSize);
}
