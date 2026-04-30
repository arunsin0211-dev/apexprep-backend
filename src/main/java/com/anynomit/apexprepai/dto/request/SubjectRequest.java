package com.anynomit.apexprepai.dto.request;

import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data

public class SubjectRequest implements Serializable {

    private String name;
    private UUID examId;

}
