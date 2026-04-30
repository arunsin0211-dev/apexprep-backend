package com.anynomit.apexprepai.service.impl.AIService;

import com.anynomit.apexprepai.dto.request.QuestionReq;
import com.anynomit.apexprepai.service.AIService;
import com.anynomit.apexprepai.util.AIUtil;
import com.anynomit.apexprepai.util.ObjectMapUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiAIService implements AIService {

    private final ChatClient chatClient;
    private final AIUtil aiUtil;
    private final ObjectMapUtil objUtil;

    // Define the models you want to cycle through
    private final List<String> models = List.of(
            "gemini-2.5-flash",
            "gemini-3-flash-preview",
            "gemini-2.5-flash-lite",
            "gemini-3.1-flash-lite-preview"
    );

    @Override
    public List<QuestionReq> generateQuestion(String examName, String subjectName, String difficulty, int totalQuestion, String testId) {
        int modelCount = models.size();
        int batchSize = totalQuestion / modelCount;

        // Create parallel tasks
        List<CompletableFuture<List<QuestionReq>>> futures = new ArrayList<>();

        for (int i = 0; i < modelCount; i++) {
            final String modelName = models.get(i);
            // Handle the remainder for the last model
            final int questionsToFetch = (i == modelCount - 1)
                    ? batchSize + (totalQuestion % modelCount)
                    : batchSize;

            futures.add(CompletableFuture.supplyAsync(() ->
                    fetchBatchFromModel(modelName, examName, subjectName, difficulty, questionsToFetch),
                    Executors.newVirtualThreadPerTaskExecutor()
            ));
        }

        // Wait for all to finish and join the lists
        List<QuestionReq> combinedAIQue =  futures.stream()
                .map(CompletableFuture::join)
                .flatMap(List::stream)
                .collect(Collectors.toList());

        return objUtil.deDuplicate(combinedAIQue);
    }

    private List<QuestionReq> fetchBatchFromModel(String model, String exam, String sub, String diff, int count) {
        String prompt = aiUtil.generatePrompt(exam, sub, diff, count);
        try {
            log.info("Requesting {} questions from model: {}", count, model);

            String rawResponse = chatClient.prompt()
                    .options(GoogleGenAiChatOptions.builder()
                            .model(model)
                            .build())
                    .system("You are a JSON generator. Never use markdown. Output only a raw JSON array.")
                    .user(prompt)
                    .call()
                    .content();

            if (!StringUtils.hasText(rawResponse)) {
                return List.of();
            }
            log.info("generate from {}", model);
            return objUtil.questionFromRawString(rawResponse);
        } catch (Exception e) {
            log.error("Model {} failed to process: {}", model, e);
            return List.of();
        }
    }
}