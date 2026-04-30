package com.anynomit.apexprepai.service.impl;

import com.anynomit.apexprepai.dto.common.IndexedQuestion;
import com.anynomit.apexprepai.dto.response.QueReview;
import com.anynomit.apexprepai.service.ResultService;
import com.anynomit.apexprepai.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ResultServiceImpl implements ResultService {

    private final RedisUtils redisUtils;

    @Override
    public List<QueReview> getQuestionReview(String testId) {

        Map<Integer, Character> userAnswer = redisUtils.getUserAnswer(testId);
        List<IndexedQuestion> indexedQuestions = redisUtils.fetchIndexedQuestions(testId);


        return indexedQuestions.stream().map(idx -> mapToReview(idx, userAnswer)).toList();
    }

    private QueReview mapToReview(IndexedQuestion idxQue, Map<Integer, Character> userAns){
        QueReview queReview = new QueReview();
        int queNum = idxQue.getQuestionNumber();
        queReview.setQuestionNumber(queNum);
        queReview.setQuestion(idxQue.getQuestion());
        queReview.setOptionA(idxQue.getOptionA());
        queReview.setOptionB(idxQue.getOptionB());
        queReview.setOptionC(idxQue.getOptionC());
        queReview.setOptionD(idxQue.getOptionD());
        queReview.setCorrectOption(idxQue.getCorrectOption());
        queReview.setExplanation(idxQue.getExplanation());

        queReview.setUserAnswer(userAns.getOrDefault(queNum,' '));

        return queReview;
    }
}
