package com.anynomit.apexprepai.service;

import com.anynomit.apexprepai.dto.request.SubjectRequest;
import com.anynomit.apexprepai.dto.response.SubjectResponse;

import java.util.List;
import java.util.UUID;

public interface SubjectService {
    List<SubjectResponse> getAllSubjects();
    List<SubjectResponse> getSubjectsByExam(UUID examId);

    SubjectResponse addSubject(SubjectRequest requestSubject);
}
