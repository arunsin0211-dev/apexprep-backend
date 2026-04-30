package com.anynomit.apexprepai.util;

import com.anynomit.apexprepai.dto.common.IndexedQuestion;
import com.anynomit.apexprepai.dto.request.QuestionReq;
import com.anynomit.apexprepai.dto.response.QueResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class ObjectMapUtil {
    private final ObjectMapper objectMapper;

    public List<QuestionReq> questionFromRawString (String rawAiResponse){

        String cleanJson = rawAiResponse.replaceAll("```json|```", "").trim();
        int startIdx = cleanJson.indexOf('[');
        cleanJson = cleanJson.substring(startIdx+1);
        String[] jsonObjects = cleanJson.split("(?<=\\}),\\s*(?=\\{)");
        String lastJson = jsonObjects[jsonObjects.length -1];
        int arrEndidx = lastJson.contains("]") ? lastJson.lastIndexOf("]") : -1;
        if(arrEndidx > 0) lastJson = lastJson.substring(0,arrEndidx);
        jsonObjects[jsonObjects.length -1 ] = lastJson;
        List<QuestionReq> processedQueList = new ArrayList<>();

        for(String str : jsonObjects){
            try{
                QuestionReq que = objectMapper.readValue(str, QuestionReq.class);
                if(!isValidQue(que)) throw new IllegalArgumentException("");
                que.setCorrectOption(Character.toUpperCase(que.getCorrectOption()));
                processedQueList.add(que);
            } catch (Exception e) {
                log.warn("Skipping Malformed Json Object :             {}",str);
            }
        }

        log.info("{} valid questions received from AIGenerated {} questions",processedQueList.size(),jsonObjects.length);

        return processedQueList;
    }


    private Boolean isValidQue(QuestionReq question){

        if (question == null) return false;

        return hasText(question.getQuestion())
                && hasText(question.getOptionA())
                && hasText(question.getOptionB())
                && hasText(question.getOptionC())
                && hasText(question.getOptionD())
                && hasText(question.getExplanation())
                && isValidOption(question.getCorrectOption());
    }

    private boolean hasText(String str){ return StringUtils.hasText(str);}

    private boolean isValidOption(Character ch){

        if(ch== null) return false;

        char upperCase = Character.toUpperCase(ch);

        return upperCase == 'A' || upperCase == 'B' || upperCase == 'C' || upperCase == 'D';
    }

    public List<QuestionReq> deDuplicate(List<QuestionReq> aiQueList){
        Map<String, QuestionReq> distinctMap = new HashMap<>();

        for(QuestionReq que : aiQueList){

            String key = que.getQuestion().trim().toLowerCase();
            distinctMap.put(key, que);
        }

        return new ArrayList<>(distinctMap.values());
    }

    public List<IndexedQuestion> serializeQuestionNum(List<QuestionReq> questionReqList) {

        if (questionReqList == null || questionReqList.isEmpty()) {
            return Collections.emptyList();
        }

        AtomicInteger counter = new AtomicInteger(1);

        return questionReqList.stream()
                .map(req -> {
                    IndexedQuestion iq = new IndexedQuestion();
                    iq.setQuestionNumber(counter.getAndIncrement());
                    iq.setQuestion(req.getQuestion());
                    iq.setOptionA(req.getOptionA());
                    iq.setOptionB(req.getOptionB());
                    iq.setOptionC(req.getOptionC());
                    iq.setOptionD(req.getOptionD());
                    iq.setCorrectOption(req.getCorrectOption());
                    iq.setExplanation(req.getExplanation());
                    return iq;
                })
                .collect(Collectors.toList());
    }

    public QueResponse mapToQueResponse(IndexedQuestion serializedQuestion) {

        if (serializedQuestion == null) {
            return null;
        }

        QueResponse response = new QueResponse();
        response.setQueNumber(serializedQuestion.getQuestionNumber());
        response.setQuestion(serializedQuestion.getQuestion());
        response.setOptionA(serializedQuestion.getOptionA());
        response.setOptionB(serializedQuestion.getOptionB());
        response.setOptionC(serializedQuestion.getOptionC());
        response.setOptionD(serializedQuestion.getOptionD());

        return response;
    }
}
