package com.anynomit.apexprepai.controller;

import java.util.List;
import java.util.UUID;

import com.anynomit.apexprepai.dto.request.ExamRequest;
import com.anynomit.apexprepai.service.ExamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.anynomit.apexprepai.dto.response.ExamResponse;

@RestController
@RequestMapping("/exam")
public class ExamController {
    private final ExamService examService;

    ExamController(ExamService examService){
        this.examService = examService;
    }

    @GetMapping
    public ResponseEntity<?> fetchAllExam(@RequestParam(value = "examId",required = false) UUID examId){
        if(examId != null){
            ExamResponse examResponse = examService.getExamById(examId);
            return ResponseEntity.ok(examResponse);
        }

        List<ExamResponse> examList = examService.getAllExamList();

        return new ResponseEntity<>(examList, HttpStatus.OK);
    }
    @PostMapping
    public ResponseEntity<ExamResponse> addExam(@RequestBody ExamRequest examRequest){
        ExamResponse examResponse = examService.addExam(examRequest);
        return ResponseEntity.ok(examResponse);
    }
}
