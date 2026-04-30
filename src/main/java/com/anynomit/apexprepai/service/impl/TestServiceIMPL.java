package com.anynomit.apexprepai.service.impl;

import com.anynomit.apexprepai.dto.common.IndexedQuestion;
import com.anynomit.apexprepai.dto.request.TestRequest;
import com.anynomit.apexprepai.dto.request.TestSubmitReq;
import com.anynomit.apexprepai.dto.response.ExamResponse;
import com.anynomit.apexprepai.dto.response.Result;
import com.anynomit.apexprepai.dto.response.SubjectDTO;
import com.anynomit.apexprepai.dto.response.TestDetails;
import com.anynomit.apexprepai.exception.ResourceNotFound;
import com.anynomit.apexprepai.exception.UnAuthorizedException;
import com.anynomit.apexprepai.service.ExamService;
import com.anynomit.apexprepai.service.TestService;
import com.anynomit.apexprepai.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestServiceIMPL implements TestService{

    private final ExamService examService;
    private final RedisUtils redisUtils;

    public Map<String, String> startTest(TestRequest req){

        String testId = generateTestId();
        String verificationCode = generateVerificationCode();

        try{
            Map<String,String> payload = new HashMap<>();
            payload.put("testId", testId);
            payload.put("examId", req.getExamId().toString());
            payload.put("subjectId", req.getSubjectId() != null ? req.getSubjectId().toString() :"");
            payload.put("difficulty", req.getDifficulty() != null ? req.getDifficulty().name() : "HARD");

            redisUtils.cacheTestMeta(req,testId);

            redisUtils.requestQuestionsGeneration(payload, testId);

            redisUtils.storeVerification(verificationCode,testId);

        }catch(Exception e){
            throw new RuntimeException(e);
        }
        log.info("Request sent for question generation......");
        return Map.of(
                "testId", testId,
                "verificationCode", verificationCode
        );
    }

    private String generateTestId(){

        return UUID.randomUUID().toString().split("-")[0].substring(0,6);
    }

    private String generateVerificationCode(){
        String chars = "0123456789";
        SecureRandom random = new SecureRandom();

        StringBuilder code = new StringBuilder();

        for(int i=0;i<6;i++){
            code.append(chars.charAt(random.nextInt(chars.length())));
        }

        return code.toString();
    }

    @Override
    public TestDetails getTestDetails(String testId, String verificationCode) {

        String cachedCode = redisUtils.getVerificationCode(testId);
        if(!cachedCode.equals(verificationCode)) throw new UnAuthorizedException("Invalid or expired testId");

        TestRequest testReq = redisUtils.getTestMeta(testId);
        if(testReq == null) throw new ResourceNotFound("Corrupted Test Data");

        ExamResponse examDetail = examService.getExamById(testReq.getExamId());

        TestDetails testDetails = new TestDetails();

        testDetails.setExamName(examDetail.getName());
        testDetails.setDurationInMin(examDetail.getDuration());
        testDetails.setTestId(testId);
        testDetails.setTotalQuestions(examDetail.getTotalQuestions());
        testDetails.setTotalMarks(examDetail.getTotalMarks());
        testDetails.setCorrectMarks(examDetail.getCorrectMarks());
        testDetails.setNegativeMark(examDetail.getNegativeMarks());
        if(testReq.getSubjectId() != null){
            String subjectName = examDetail.getSubjectsName().stream().filter(sub -> sub.getId().equals(testReq.getSubjectId())).findFirst().map(SubjectDTO::getName).orElse("");
            testDetails.setSubjectName(subjectName);
        }

        redisUtils.cacheTestDetails(testDetails, testId);

        return testDetails;
    }

    @Override
    public void validateUserAnswers(String testId, TestSubmitReq submitReq, String code) {

        List<IndexedQuestion> cachedQuestion = redisUtils.fetchIndexedQuestions(testId);
        Map<Integer, Character> cachedAnswer = new HashMap<>();

        for(IndexedQuestion que: cachedQuestion){
            cachedAnswer.put(que.getQuestionNumber(), que.getCorrectOption());
        }

        redisUtils.cacheUserAnswer(submitReq.getAnswers(), testId);
        TestDetails testDetails = redisUtils.getTestDetails(testId);

        double score = 0;
        int correctMark = testDetails.getCorrectMarks();
        double negativeMark = testDetails.getNegativeMark();
        int correctQue = 0;
        for(int questionNum : submitReq.getAnswers().keySet()){

           Character correctAns = cachedAnswer.get(questionNum);
           Character userAns = submitReq.getAnswers().get(questionNum);

           if(correctAns.equals(userAns)){
               score += correctMark;
               correctQue++;
           }else {
               score -= negativeMark;
           }
        }
        score = Math.round(score * 100.0) / 100.0;

        Result result = new Result();
        result.setTestId(testId);
        result.setScore(score);
        result.setAttemptedQue(submitReq.getAnswers().size());
        result.setCorrectQue(correctQue);
        result.setTimeLeft(submitReq.getSecLeft());

        redisUtils.cacheTestScore(result, testId);

    }
}