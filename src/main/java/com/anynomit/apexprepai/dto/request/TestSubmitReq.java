package com.anynomit.apexprepai.dto.request;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public class TestSubmitReq implements Serializable {

    private Map<Integer, Character> answers;
    private int secLeft;
}
