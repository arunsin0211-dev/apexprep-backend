package com.anynomit.apexprepai.service.impl.AIService;

import com.anynomit.apexprepai.dto.request.QuestionReq;
import com.anynomit.apexprepai.service.AIService;
import com.anynomit.apexprepai.util.AIUtil;
import com.anynomit.apexprepai.util.ObjectMapUtil;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
@Service
@Slf4j
public class GroqAIService implements AIService {

    private final AIUtil aiUtil;
    private final List<OpenAIClient> openAIClientList;
    private final ObjectMapUtil objectMapUtil;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    // Models strictly limited to your selection
    private final List<String> availableModels = Arrays.asList(
            "llama-3.1-8b-instant",
            "groq/compound",
            "moonshotai/kimi-k2-instruct",
            "openai/gpt-oss-120b"
    );

    public GroqAIService(@Value("${groq.api.keys}") List<String> apiKeys, AIUtil aiUtil, ObjectMapUtil objectMapUtil) {
        this.aiUtil = aiUtil;
        this.objectMapUtil = objectMapUtil;
        this.openAIClientList = apiKeys.stream()
                .map(key -> OpenAIOkHttpClient.builder()
                        .apiKey(key)
                        .baseUrl("https://api.groq.com/openai/v1")
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionReq> generateQuestion(String examName, String subjectName, String difficulty, int totalQuestion, String testId) {
        // Logic for 25-40 batches.
        // Example: 100 -> 3 batches of 25, 1 batch of 25.
        // Example: 120 -> 3 batches of 25, 1 batch of 45.
        int chunkSize = 25;
        int totalChunks = totalQuestion / chunkSize;
        if(totalChunks == 0) totalChunks =1;

        int baseSize = totalQuestion / totalChunks;
        int remainder = totalQuestion % totalChunks;

        List<CompletableFuture<List<QuestionReq>>> futures = new ArrayList<>();

        for (int i = 0; i < totalChunks; i++) {
            // Rule 2: Last batch is greater in size (Base + Remainder)
            final int currentSize = (i == totalChunks - 1) ? baseSize + remainder : baseSize;

            futures.add(CompletableFuture.supplyAsync(() ->
                    generateChunk(examName, subjectName, difficulty, currentSize), executor));
        }

        List<QuestionReq> questionAIList = futures.stream()
                .map(f -> {
                    try {
                        return f.join();
                    } catch (Exception e) {
                        log.error("Chunk execution failed: {}", e.getMessage());
                        return new ArrayList<QuestionReq>();
                    }
                })
                .flatMap(List::stream)
                .collect(Collectors.toList());

        return objectMapUtil.deDuplicate(questionAIList);
    }

    private List<QuestionReq> generateChunk(String exam, String subject, String difficulty, int size) {
        List<QuestionReq> chunkList = new ArrayList<>();
        int remaining = size;

        // Try available models sequentially for this specific chunk
        for (String model : availableModels) {
            if (remaining <= 0) break;

            log.info("Chunk processing: Model {} attempting to generate {}/{} remaining questions", model, remaining, size);
            String prompt = aiUtil.generatePrompt(exam, subject, difficulty, remaining);

            List<QuestionReq> modelList = callModelsWithKeyRotation(model, prompt);

            if (!modelList.isEmpty()) {
                chunkList.addAll(modelList);
                remaining -= modelList.size();
            }
        }

        if (remaining > 0) {
            log.warn("Chunk partially failed. Could only generate {} out of {} questions", chunkList.size(), size);
        }

        return chunkList;
    }

    private List<QuestionReq> callModelsWithKeyRotation(String model, String prompt) {
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model(model)
                .addSystemMessage("You are an expert exam paper setter. Strictly follow JSON Schema. Output ONLY a raw JSON array.")
                .addUserMessage(prompt)
                .temperature(0.6)
                .maxCompletionTokens(4000)
                .build();

        // Randomize start key to distribute load across API keys
        int startIndex = ThreadLocalRandom.current().nextInt(openAIClientList.size());

        for (int i = 0; i < openAIClientList.size(); i++) {
            OpenAIClient client = openAIClientList.get((startIndex + i) % openAIClientList.size());
            try {
                ChatCompletion completion = client.chat().completions().create(params);
                String rawResponse = completion.choices().get(0).message().content().orElse("");

                List<QuestionReq> results = objectMapUtil.questionFromRawString(rawResponse);

                // If we got something, return it (even if partial)
                if (!results.isEmpty()) return results;

            } catch (Exception e) {
                String error = e.getMessage().toLowerCase();
                log.error("Error on model {}: {}", model, error);

                // If it's a quota/rate limit, try the next API key
                if (error.contains("quota") || error.contains("rate limit") || error.contains("429")) {
                    continue;
                }
                // For other errors (invalid model, etc.), stop trying this model and move to the next in availableModels
                break;
            }
        }

        return List.of();
    }
}