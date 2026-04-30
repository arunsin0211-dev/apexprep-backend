package com.anynomit.apexprepai.util;

import com.anynomit.apexprepai.dto.common.IndexedQuestion;
import com.anynomit.apexprepai.dto.request.QuestionReq;
import com.anynomit.apexprepai.dto.request.TestRequest;
import com.anynomit.apexprepai.dto.response.QueResponse;
import com.anynomit.apexprepai.dto.response.Result;
import com.anynomit.apexprepai.dto.response.TestDetails;
import com.anynomit.apexprepai.enums.JobStatus;
import com.anynomit.apexprepai.exception.ResourceNotFound;
import com.anynomit.apexprepai.exception.UnAuthorizedException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class RedisUtils {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private static final String STREAM_NAME = "test-generation-stream";
    private final ObjectMapUtil objectMapUtil;


    @Scheduled(fixedRate = 600000)
    public void trimStream() {
        long tenMinutesAgo = System.currentTimeMillis() - (10 * 60 * 1000);
        String minId = tenMinutesAgo + "-0";

        redisTemplate.execute((RedisCallback<Object>) connection -> {
            // We need to convert our Strings to byte arrays
            byte[] rawKey = STREAM_NAME.getBytes();
            byte[] rawMinId = minId.getBytes();

            // Execute the command: XTRIM key MINID min-id
            // The execute method takes the command name and the arguments as byte arrays
            return connection.execute("XTRIM",rawKey,"MINID".getBytes(),rawMinId);
        });
    }

    public void requestQuestionsGeneration(Map<String,String > payload,String testId){

       statusUpdater(JobStatus.INITIALIZING,testId);

       redisTemplate.opsForStream().add(
               StreamRecords.mapBacked(payload)
               .withStreamKey(STREAM_NAME)
       );
    }

    public void statusUpdater(@NonNull JobStatus jobStatus, String testId){

        redisTemplate.opsForValue().set("status:test:"+testId, jobStatus.name(), Duration.ofMinutes(30));
    }

    public JobStatus getJobStatus(String testId){
        return JobStatus.valueOf( redisTemplate.opsForValue().get("status:test:"+testId));
    }

    public void storeVerification(String verificationCode, String testId){
        redisTemplate.opsForValue().set("code:test:"+testId,verificationCode,Duration.ofMinutes(300));
    }

    public @NonNull String getVerificationCode(String testId){
        String cachedCode =  redisTemplate.opsForValue().get("code:test:"+testId);
        if(cachedCode == null) return "";
        return cachedCode;
    }

    public @NonNull String deleteVerificationCode(String testId){

        String cachedCode =  redisTemplate.opsForValue().getAndDelete("code:test:"+testId);
        return cachedCode==null ? "" : cachedCode;
    }

    public void cacheTestMeta(TestRequest testReq, String testId){

        try{
            redisTemplate.opsForValue().set(
                    "meta:test:"+testId,
                    objectMapper.writeValueAsString(testReq),
                    Duration.ofMinutes(300)
            );
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }

    }

    public TestRequest getTestMeta(String testId){

        String cachedMeta = redisTemplate.opsForValue().get("meta:test:"+testId);
        if(cachedMeta == null) throw new ResourceNotFound("No Test details found for testId : "+testId);

        try{
            return objectMapper.readValue(cachedMeta,TestRequest.class);
        } catch (JsonProcessingException e) {
            log.error("error at REDIS UTIL Line 96 ---->       {}",e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    public void cacheQuestions(List<QuestionReq> queList, String testId){

        try{
            redisTemplate.opsForValue().set(
                    "question:test:"+testId,
                    objectMapper.writeValueAsString(queList),
                    Duration.ofMinutes(60));
        } catch (Exception e) {
            log.warn("Couldn't cache question due to {}",e.getMessage());
        }
    }

    public List<QueResponse> fetchCachedQuestion(String testId){

        String queListJson = redisTemplate.opsForValue().get("question:test:"+testId);

        if(!StringUtils.hasText(queListJson)){
            statusUpdater(JobStatus.FAILED, testId);
            return new ArrayList<>();
        }

        try {
            List<QuestionReq> questionReqList = objectMapper.readValue(queListJson, new TypeReference<List<QuestionReq>>() {});
            Collections.shuffle(questionReqList);
            List<IndexedQuestion> serializedList = objectMapUtil.serializeQuestionNum(questionReqList);

            cacheIndexedQuestion(serializedList, testId);

            return serializedList.stream().map(objectMapUtil::mapToQueResponse).collect(Collectors.toList());

        } catch (Exception e) {
            log.warn("");
            statusUpdater(JobStatus.FAILED, testId);
            return new ArrayList<>();
        }
    }

    private void cacheIndexedQuestion(List<IndexedQuestion> questionList, String testId){

        try{
            redisTemplate.opsForValue().set(
                    "answer:testId"+testId,
                    objectMapper.writeValueAsString(questionList),
                    Duration.ofHours(5));
        } catch (Exception e) {
            log.warn("Failed to cache indexed question. Will use AI for evaluation......");
        }
    }

    public List<IndexedQuestion> fetchIndexedQuestions(String testId){
        try{
            String cachedJson = redisTemplate.opsForValue().get("answer:testId"+testId);
            if(! StringUtils.hasText(cachedJson)) return List.of();
            return objectMapper.readValue(cachedJson, new TypeReference<List<IndexedQuestion>>() {});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void cacheUserAnswer(Map<Integer, Character> userAnswer, String testId){
        try{
            redisTemplate.opsForValue().set(
                    "attempted:test:"+testId,
                    objectMapper.writeValueAsString(userAnswer),
                    Duration.ofMinutes(60)
            );
        } catch (Exception e) {
            log.warn("error caching user answers..... for test ID: {}",testId);
        }
    }

    public Map<Integer, Character> getUserAnswer(String testId){

        String answerCache = redisTemplate.opsForValue().get("attempted:test:"+testId);
        if(answerCache == null) throw new ResourceNotFound("No user Answer Found");

        try {
            return objectMapper.readValue(answerCache, new TypeReference<Map<Integer, Character>>() {});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public void cacheTestScore(Result result, String testId){
        try{
            redisTemplate.opsForValue().set(
                    "result:test:"+testId,
                    objectMapper.writeValueAsString(result),
                    Duration.ofMinutes(60)
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Result getTestScore(String testId){
        String scoreStr = redisTemplate.opsForValue().get("result:test:"+testId);
        if(scoreStr == null) throw new ResourceNotFound("Invalid TestId or not submitted yet");
        try{
            return objectMapper.readValue(scoreStr, Result.class);
        }catch (JsonProcessingException e){
            throw new RuntimeException(e.getMessage());
        }
    }

    public void cacheTestDetails(TestDetails testDetails, String testId){
        try{
            redisTemplate.opsForValue().set(
                    "details:test:"+testId,
                    objectMapper.writeValueAsString(testDetails),
                    Duration.ofMinutes(300)
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public TestDetails getTestDetails(String testId){
        try{
           String testDetailsJson = redisTemplate.opsForValue().get("details:test:"+testId);
           if(testDetailsJson == null ) throw new ResourceNotFound("No test Details");
           return  objectMapper.readValue(testDetailsJson, TestDetails.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
