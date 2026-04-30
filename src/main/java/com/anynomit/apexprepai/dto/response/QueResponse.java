package com.anynomit.apexprepai.dto.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class QueResponse implements Serializable {
    private int queNumber;
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
}
