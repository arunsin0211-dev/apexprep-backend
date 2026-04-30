package com.anynomit.apexprepai.dto.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class QueReview implements Serializable {

    private int questionNumber;
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private char userAnswer = ' ';
    private char correctOption;
    private String explanation;

    public String toString(){
        return String.format("Question %d : %s /n OptionA : %s /n OptionB: %s /n OptionC : %s /n OptionD : %s /n Explanation : %s",questionNumber,question,optionA,optionB,optionC,optionD,explanation);
    }

}
