package com.anynomit.apexprepai.util;

import com.anynomit.apexprepai.dto.request.QuestionReq;
import com.anynomit.apexprepai.dto.response.ExamResponse;
import com.anynomit.apexprepai.dto.response.SubjectDTO;
import com.anynomit.apexprepai.enums.Difficulty;
import com.anynomit.apexprepai.enums.JobStatus;
import com.anynomit.apexprepai.service.AIService;
import com.anynomit.apexprepai.service.ExamService;
import com.anynomit.apexprepai.service.QuestionService;
import com.anynomit.apexprepai.service.impl.AIService.GeminiAIService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class TestEventListener implements StreamListener<String, MapRecord<String, String, String>> {

    private final StreamMessageListenerContainer<String, MapRecord<String, String, String>> container;
    private final StringRedisTemplate redisTemplate;
    private final TaskExecutor taskExecutor;
    private final RedisUtils redisUtils;
    private final ExamService examService;
    private final QuestionService queService;
    private final AIService groqAIService;
    private final AIService geminiAIService;

    @PostConstruct
    public void init(){
        try{
            redisTemplate.opsForStream().createGroup("test-generation-stream","apex-group");
        } catch (Exception e) {
            log.info("Consumer group already exist.          Proceeding.......");
        }

        container.receive(
                Consumer.from("apex-group","instanceId-1"),
                StreamOffset.create("test-generation-stream", ReadOffset.lastConsumed()),
                this
        );

        container.start();

        log.info("Testing the instance of geminiAIService:       {}",geminiAIService.getClass().getSimpleName());
        log.info("Testing the instance of groqAIService:       {}",groqAIService.getClass().getSimpleName());
    }

    @Override
    public void onMessage(MapRecord<String, String, String> message) {
        String id = message.getId().getValue();
        long messageTimestamp = Long.parseLong(id.split("-")[0]);
        long currentTime = System.currentTimeMillis();

        // 2. Check if message is older than 60 seconds (60,000 ms)
        if (currentTime - messageTimestamp > 60000) {
            log.warn("Skipping stale message: {} ({}ms old)", id, (currentTime - messageTimestamp));
            // Acknowledge so it's removed from the pending list and never seen again
            redisTemplate.opsForStream().acknowledge("test-generation-stream", "apex-group", message.getId());
            return;
        }

        log.info("Received a event: {}",message.getId());
        redisTemplate.opsForStream().acknowledge("apex-group", message);

        Map<String, String> payload = message.getValue();
        String testId = payload.get("testId");
        UUID examId = null;
        try{
            examId = UUID.fromString(payload.get("examId"));
        } catch (Exception e) {
            log.error("Error at TEST Event Listener on Line 67 due to invalid Exam UUID");
            return;
        }

        UUID subjectId = null;
        try{
            subjectId = UUID.fromString(payload.get("subjectId"));
        } catch (Exception ignored) {}

        String difficulty = payload.get("difficulty");

        redisUtils.statusUpdater(JobStatus.GENERATING,testId);

        final UUID finalExamId = examId;
        final UUID finalSubjectId = subjectId;

        CompletableFuture.runAsync(()->{
            generateQuestions(finalExamId,finalSubjectId,difficulty,testId);
        },taskExecutor);
    }

    @PreDestroy
    public void stop(){
        container.stop();
    }


    private void generateQuestions(UUID examId, UUID subjectId, String difficulty, String testId){

        ExamResponse examResponse = examService.getExamById(examId);

        String exam = examResponse.getName();
        String subject = examResponse.getSubjectsName().stream().filter(sub -> sub.getId().equals(subjectId)).map(SubjectDTO::getName).findFirst().orElse("");
        int totalQuestion = examResponse.getTotalQuestions();

        List<QuestionReq> aiQueList = geminiAIService.generateQuestion(exam,subject,difficulty,totalQuestion, testId);
        log.info("Gemini generated {} valid questions. ",aiQueList.size());

        if(!aiQueList.isEmpty() && !subject.isEmpty()){
            log.info("saving {} AI Generated questions to DB......",aiQueList.size());
            queService.addQuestions(aiQueList, examId, subjectId, Difficulty.valueOf(difficulty));
        }
        log.info("trying GroqAI for generation");

        if(aiQueList.size() < totalQuestion && totalQuestion - aiQueList.size() > 10){
            List<QuestionReq> aiList  = groqAIService.generateQuestion(exam, subject, difficulty, totalQuestion-aiQueList.size(), testId);
            log.info("groq generated {}",aiList.size());
            if(!aiList.isEmpty()) aiQueList.addAll(aiList);
        }

        redisUtils.statusUpdater(JobStatus.PROCESSING,testId);

        List<QuestionReq> finalQueList = aiQueList.stream().limit(totalQuestion).collect(Collectors.toList());

        if(finalQueList.size() < totalQuestion){
            log.info("falling short of {} questions", totalQuestion - finalQueList.size());

            if(!subject.isEmpty()){
                finalQueList.addAll(queService.fetchDBQuestions(examId,subjectId, Difficulty.valueOf(difficulty), totalQuestion-finalQueList.size()));
            }else {
                finalQueList.addAll(queService.fetchDBQuestions(examId, Difficulty.valueOf(difficulty), totalQuestion-finalQueList.size()));
            }
        }

        log.info("reached 149 ...");
        Collections.shuffle(aiQueList);

        if(finalQueList.isEmpty()){
            redisUtils.statusUpdater(JobStatus.FAILED, testId);
            log.error("No Question could be generated for TestId: {}",testId);
            return;
        }

        redisUtils.cacheQuestions(finalQueList, testId);
        redisUtils.statusUpdater(JobStatus.READY, testId);

    }
}
