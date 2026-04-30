package com.anynomit.apexprepai.controller;

import com.anynomit.apexprepai.dto.request.SubjectRequest;
import com.anynomit.apexprepai.dto.response.SubjectResponse;
import com.anynomit.apexprepai.service.SubjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/subject")
public class SubjectController {
    private final SubjectService subService;

    SubjectController(SubjectService subservice){
        subService = subservice;
    }


    @GetMapping
    public ResponseEntity<List<SubjectResponse>> fetchExamSubjects(@RequestParam(value = "exam",required = false) UUID examId){

        if(examId==null){
            List<SubjectResponse> subList = subService.getAllSubjects();

            return new ResponseEntity<>(subList,HttpStatus.OK);
        }

        List<SubjectResponse> subList = subService.getSubjectsByExam(examId);
        return new ResponseEntity<>(subList, HttpStatus.OK);
    }


    @PostMapping
    public ResponseEntity<SubjectResponse> addSubject(@RequestBody SubjectRequest subRequest){
        SubjectResponse subResponse = subService.addSubject(subRequest);
        return ResponseEntity.ok(subResponse);
    }

}
