package com.anynomit.apexprepai.service.impl;

import com.anynomit.apexprepai.Entity.QuestionEntity;
import com.anynomit.apexprepai.dto.request.QuestionReq;
import com.anynomit.apexprepai.enums.Difficulty;
import com.anynomit.apexprepai.enums.Option;
import com.anynomit.apexprepai.repo.QuestionRepo;
import com.anynomit.apexprepai.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.util.StringUtils.hasText;

@Service
@Slf4j
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepo questionRepo;

    @Override
    public List<QuestionReq> fetchDBQuestions(UUID examId, UUID subjectId, Difficulty difficulty, int questionSize) {

        List<QuestionEntity> entities = questionRepo.findRandomQuestions(examId, subjectId, difficulty.name(), questionSize);

        if(entities.isEmpty()) return List.of();

        return entities.stream()
                .map(this::mapToReq)
                .collect(Collectors.toList());
    }


    @Override
    public List<QuestionReq> fetchDBQuestions(UUID examId, Difficulty difficulty, int questionSize) {


        List<QuestionEntity> entities = questionRepo.findRandomQuestions(examId, difficulty.name(), questionSize);

        if (entities.isEmpty()) return List.of();

        return entities.stream()
                .map(this::mapToReq)
                .collect(Collectors.toList());
    }


    @Override
    public void addQuestions(List<QuestionReq> questionList, UUID examId, UUID subjectId, Difficulty difficulty) {

        if(examId == null || subjectId == null) return;

        List<QuestionEntity> validEntities = filterValidQuestionEntity(questionList);
        validEntities.forEach(q -> {
            q.setExam_id(examId);
            q.setSubject_id(subjectId);
            q.setDifficulty(difficulty);
        });

        questionRepo.saveAll(validEntities);
    }


    private List<QuestionEntity> filterValidQuestionEntity(List<QuestionReq> questionReqList){

        if (questionReqList == null || questionReqList.isEmpty()) return List.of();

        return questionReqList.stream()
                .filter(this::isValid)
                .map(this::mapToEntity)
                .collect(Collectors.toList());
    }


    private boolean isValid(QuestionReq q){

        if (q == null) return false;

        if (!hasText(q.getQuestion()) ||
                !hasText(q.getOptionA()) ||
                !hasText(q.getOptionB()) ||
                !hasText(q.getOptionC()) ||
                !hasText(q.getOptionD())) {
            return false;
        }

        if (q.getCorrectOption() == null) return false;

        char ch = Character.toUpperCase(q.getCorrectOption());

        if (ch != 'A' && ch != 'B' && ch != 'C' && ch != 'D') return false;

        // 🔥 Avoid duplicate options
        Set<String> options = new HashSet<>();

        options.add(q.getOptionA().trim());
        options.add(q.getOptionB().trim());
        options.add(q.getOptionC().trim());
        options.add(q.getOptionD().trim());

        return options.size() >= 4;
    }


    private QuestionEntity mapToEntity(QuestionReq q){

        QuestionEntity entity = new QuestionEntity();

        entity.setQuestion(normalize(q.getQuestion()));
        entity.setOptionA(normalize(q.getOptionA()));
        entity.setOptionB(normalize(q.getOptionB()));
        entity.setOptionC(normalize(q.getOptionC()));
        entity.setOptionD(normalize(q.getOptionD()));

        entity.setCorrectAnswer(mapOption(q.getCorrectOption()));
        entity.setExplanation(normalize(q.getExplanation()));

        entity.setVerified(false); // AI generated → not verified yet

        return entity;
    }


    private Option mapOption(Character ch){
        return Option.valueOf(String.valueOf(Character.toUpperCase(ch)));
    }


    private String normalize(String str){
        if (str == null) return null;

        return str
                .replaceAll("\\s+", " ")
                .trim();
    }


    private QuestionReq mapToReq(QuestionEntity e) {

        QuestionReq req = new QuestionReq();

        req.setQuestion(e.getQuestion());
        req.setOptionA(e.getOptionA());
        req.setOptionB(e.getOptionB());
        req.setOptionC(e.getOptionC());
        req.setOptionD(e.getOptionD());

        req.setCorrectOption(e.getCorrectAnswer().name().charAt(0));
        req.setExplanation(e.getExplanation());

        return req;
    }
}
