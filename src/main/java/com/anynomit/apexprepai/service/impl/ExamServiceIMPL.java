package com.anynomit.apexprepai.service.impl;

import com.anynomit.apexprepai.Entity.ExamEntity;
import com.anynomit.apexprepai.dto.request.ExamRequest;
import com.anynomit.apexprepai.dto.response.ExamResponse;
import com.anynomit.apexprepai.dto.response.SubjectDTO;
import com.anynomit.apexprepai.exception.UnAuthorizedException;
import com.anynomit.apexprepai.repo.ExamRepo;
import com.anynomit.apexprepai.service.ExamService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExamServiceIMPL implements ExamService {

    private final ExamRepo examRepo;

    public ExamServiceIMPL(ExamRepo examRepo) {
        this.examRepo = examRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getAllExamList() {
         List<ExamEntity> examList = examRepo.findAllWithSubjects();

        return examList.stream().map(exam -> {
            ExamResponse examResponse = new ExamResponse();
            examResponse.setId(exam.getId());
            examResponse.setName(exam.getName());
            examResponse.setFullName(exam.getFullName());
            examResponse.setColor(exam.getColor());
            examResponse.setIconIdx(exam.getIconIdx()-1);
            examResponse.setDuration(exam.getDuration());
            examResponse.setNegativeMarks(exam.getNegativeMarks());
            examResponse.setCorrectMarks(exam.getCorrectMarks());
            examResponse.setTotalMarks(exam.getTotalMarks());
            examResponse.setTotalQuestions(exam.getTotalQuestions());
            examResponse.setSubjectsName(exam.getSubjects().stream().map(sub ->{
                return new SubjectDTO(sub.getId(),sub.getName());
            }).collect(Collectors.toList()));

            return examResponse;
        }).toList();
    }

    public ExamResponse addExam(ExamRequest examRequest){
        if(!examRequest.getSecretCode().equals("TRADITIONALIZES")) throw new RuntimeException("SecretCodeMisMAtch");

        ExamEntity examEntity = getExamEntity(examRequest);

        ExamEntity savedExam = examRepo.save(examEntity);

        ExamResponse examResponse = new ExamResponse();

        examResponse.setId(savedExam.getId());
        examResponse.setName(savedExam.getName());
        examResponse.setFullName(savedExam.getFullName());
        examResponse.setColor(savedExam.getColor());
        examResponse.setIconIdx(savedExam.getIconIdx()-1);
        examResponse.setDuration(savedExam.getDuration());
        examResponse.setNegativeMarks(savedExam.getNegativeMarks());
        examResponse.setCorrectMarks(savedExam.getCorrectMarks());
        examResponse.setTotalMarks(savedExam.getTotalMarks());
        examResponse.setTotalQuestions(savedExam.getTotalQuestions());
        examResponse.setSubjectsName(savedExam.getSubjects().stream().map(sub -> {
            return new SubjectDTO(sub.getId(),sub.getName());
        }).collect(Collectors.toList()));

        return examResponse;
    }

    private static @NonNull ExamEntity getExamEntity(ExamRequest examRequest) {
        ExamEntity examEntity = new ExamEntity();

        examEntity.setName(examRequest.getName());
        examEntity.setFullName(examRequest.getFullName());
        examEntity.setColor(examRequest.getColor());
        examEntity.setDuration(examRequest.getDuration());
        examEntity.setNegativeMarks(examRequest.getNegativeMarks());
        examEntity.setCorrectMarks(examRequest.getCorrectMarks());
        examEntity.setTotalMarks(examRequest.getTotalMarks());
        examEntity.setTotalQuestions(examRequest.getTotalQuestions());
        return examEntity;
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResponse getExamById(UUID examId) {
        ExamEntity exam = examRepo.findByIdWithSubjects(examId).orElse(null);
        if(exam == null) throw new UnAuthorizedException("no exam found");
        ExamResponse examResponse = new ExamResponse();

        examResponse.setId(exam.getId());
        examResponse.setName(exam.getName());
        examResponse.setFullName(exam.getFullName());
        examResponse.setColor(exam.getColor());
        examResponse.setIconIdx(exam.getIconIdx()-1);
        examResponse.setDuration(exam.getDuration());
        examResponse.setNegativeMarks(exam.getNegativeMarks());
        examResponse.setCorrectMarks(exam.getCorrectMarks());
        examResponse.setTotalMarks(exam.getTotalMarks());
        examResponse.setTotalQuestions(exam.getTotalQuestions());
        examResponse.setSubjectsName(exam.getSubjects().stream().map(sub -> {
            return new SubjectDTO(sub.getId(),sub.getName());
        }).collect(Collectors.toList()));

        return examResponse;
    }
}
