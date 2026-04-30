package com.anynomit.apexprepai.service.impl;

import com.anynomit.apexprepai.Entity.ExamEntity;
import com.anynomit.apexprepai.Entity.SubjectEntity;
import com.anynomit.apexprepai.dto.request.SubjectRequest;
import com.anynomit.apexprepai.dto.response.SubjectResponse;
import com.anynomit.apexprepai.repo.ExamRepo;
import com.anynomit.apexprepai.repo.SubjectRepo;
import com.anynomit.apexprepai.service.SubjectService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SubjectServiceIMPL implements SubjectService {
    private final SubjectRepo subRepo;
    private final ExamRepo examRepo;

    SubjectServiceIMPL(SubjectRepo subrepo, ExamRepo examrepo){
        subRepo = subrepo;
        examRepo = examrepo;
    }

    @Override
    public List<SubjectResponse> getAllSubjects() {
        List<SubjectEntity> subjectList =  subRepo.findAll();

        return subjectList.stream().map(sub->{
            SubjectResponse subResponse = new SubjectResponse();
            subResponse.setExam_Id(sub.getExam().getId());
            subResponse.setId(sub.getId());
            subResponse.setExam(sub.getExam().getName());
            subResponse.setName(sub.getName());

            return subResponse;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SubjectResponse> getSubjectsByExam(UUID examId) {
        List<SubjectEntity> subjectList = subRepo.findByExamId(examId);

        return subjectList.stream().map(sub -> {
            SubjectResponse subResponse = new SubjectResponse();
            subResponse.setExam_Id(sub.getExam().getId());
            subResponse.setId(sub.getId());
            subResponse.setExam(sub.getExam().getName());
            subResponse.setName(sub.getName());
            return subResponse;
        }).collect(Collectors.toList());
    }

    @Override
    public SubjectResponse addSubject(SubjectRequest requestSubject) {
        UUID examId = requestSubject.getExamId();
        ExamEntity exam = examRepo.getReferenceById(examId);
        SubjectEntity subEntity = new SubjectEntity();
        subEntity.setExam(exam);
        subEntity.setName(requestSubject.getName());

        SubjectEntity savedEntity = subRepo.save(subEntity);
        SubjectResponse subResponse = new SubjectResponse();
        subResponse.setName(savedEntity.getName());
        subResponse.setExam(savedEntity.getExam().getName());
        subResponse.setId(savedEntity.getId());
        subResponse.setExam_Id(savedEntity.getExam().getId());

        return subResponse;
    }

}
