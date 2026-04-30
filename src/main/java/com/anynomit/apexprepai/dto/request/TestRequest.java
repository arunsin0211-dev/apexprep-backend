package com.anynomit.apexprepai.dto.request;

import com.anynomit.apexprepai.enums.Difficulty;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data
public class TestRequest implements Serializable {

    private UUID examId;
    private UUID subjectId = null;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Difficulty difficulty;
}
