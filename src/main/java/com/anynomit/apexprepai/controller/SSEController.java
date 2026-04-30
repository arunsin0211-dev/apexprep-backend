package com.anynomit.apexprepai.controller;

import com.anynomit.apexprepai.dto.response.QueResponse;
import com.anynomit.apexprepai.dto.response.QueReview;
import com.anynomit.apexprepai.enums.JobStatus;
import com.anynomit.apexprepai.service.ResultService;
import com.anynomit.apexprepai.service.TestService;
import com.anynomit.apexprepai.util.RedisUtils;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/stream")
public class SSEController {

    private final TestService testService;
    private final RedisUtils redisUtils;
    private final ResultService resultService;

    private final ExecutorService executor = Executors.newFixedThreadPool(30);

    @GetMapping("/test/{testId}")
    public SseEmitter fetchAllQueByTestId(@PathVariable("testId") String testId) {

        SseEmitter emitter = new SseEmitter(300_000L); // 5 min timeout

        emitter.onError(e -> log.error("SSE error for {}", testId, e));

        executor.submit(() -> {
            try {
                JobStatus lastStatus = null;
                boolean active = true;
                long heartBeat = System.currentTimeMillis();

                while (active) {

                    // ❤️ Heartbeat every 20 sec
                    if (System.currentTimeMillis() - heartBeat > 20000) {
                        emitter.send(SseEmitter.event().comment("keep-alive"));
                        heartBeat = System.currentTimeMillis();
                    }

                    JobStatus currentStatus = redisUtils.getJobStatus(testId);

                    // Send status only if changed
                    if (currentStatus != lastStatus) {
                        emitter.send(
                                SseEmitter.event()
                                        .name("status")
                                        .data(currentStatus.name(), MediaType.TEXT_PLAIN)
                        );
                        lastStatus = currentStatus;
                    }

//                     ✅ When READY → send questions in batches
                    if (currentStatus == JobStatus.READY) {

                        List<QueResponse> questions = redisUtils.fetchCachedQuestion(testId);

                        int batchSize = 10;
                        int total = questions.size();

                        log.info("Sending {} questions in batches for test {}", total, testId);

                        for (int i = 0; i < total; i += batchSize) {
                            int end = Math.min(i + batchSize, total);
                            List<QueResponse> batch = questions.subList(i, end);

                            emitter.send(
                                    SseEmitter.event()
                                            .name("questions-batch")
                                            .data(batch, MediaType.APPLICATION_JSON)
                            );

                            // Small delay to avoid network flooding
                            Thread.sleep(200);
                        }

                        // Final event
                        emitter.send(
                                SseEmitter.event()
                                        .name("complete")
                                        .data("All questions sent")
                        );

                        active = false;
                    }

                    // ❌ Failure case
                    else if (currentStatus == JobStatus.FAILED) {
                        log.info("Sending JobStatus Failed for testId: {}",testId);
                        emitter.send(
                                SseEmitter.event()
                                        .name("error")
                                        .data("Test generation failed")
                        );

                        active = false;
                    }

                    Thread.sleep(1500); // reduce load
                }

                emitter.complete();

            } catch (Exception e) {
                log.error("Error in SSE for testId {}", testId, e);
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    @GetMapping("/result/{testId}")
    public SseEmitter fetchAnswerReview(@PathVariable("testId") String testId){
        SseEmitter emitter = new SseEmitter();
        log.info("SSE connection created for testId: {}", testId);

        executor.submit(() -> {
            try {
                List<QueReview> reviewList = resultService.getQuestionReview(testId);
                int batchSize = 10;
                int total = reviewList.size();

                for (int i = 0; i < total; i += batchSize) {
                    int end = Math.min(i + batchSize, total);
                    List<QueReview> batch = reviewList.subList(i, end);

                    emitter.send(SseEmitter.event()
                            .name("result-batch")
                            .data(batch, MediaType.APPLICATION_JSON));

                    // Pacing for frontend animation/UX
                    Thread.sleep(150);
                }
                emitter.send(SseEmitter.event().name("complete").data("done"));
                emitter.complete();
            } catch (Exception e) {
                log.error("Error in Result SSE for testId {}: {}", testId, e.getMessage());
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }
}