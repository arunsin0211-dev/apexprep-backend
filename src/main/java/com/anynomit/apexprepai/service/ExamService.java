package com.anynomit.apexprepai.service;

import java.util.List;
import java.util.UUID;

import com.anynomit.apexprepai.dto.request.ExamRequest;
import com.anynomit.apexprepai.dto.response.ExamResponse;

public interface ExamService {
    
    List<ExamResponse> getAllExamList();
    ExamResponse addExam(ExamRequest requestExam);

    ExamResponse getExamById(UUID examId);
}
