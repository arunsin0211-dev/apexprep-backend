package com.anynomit.apexprepai.dto.response;

import java.io.Serializable;
import java.util.UUID;

import lombok.Data;

@Data
public class SubjectResponse implements Serializable {
    
    private UUID id;

    private String name;

    private UUID exam_Id;

    private String exam;

}
