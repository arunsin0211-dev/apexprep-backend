package com.anynomit.apexprepai.dto.common;

import lombok.Data;

@Data
public class IndexedQuestion {

    private int questionNumber;
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private Character correctOption;
    private String explanation;
}
