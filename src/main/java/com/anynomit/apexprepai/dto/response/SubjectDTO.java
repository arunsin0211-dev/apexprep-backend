package com.anynomit.apexprepai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data
@AllArgsConstructor
public class SubjectDTO implements Serializable {
    private UUID id;
    private String name;

}
