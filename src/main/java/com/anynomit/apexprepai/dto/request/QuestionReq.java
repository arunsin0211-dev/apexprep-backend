package com.anynomit.apexprepai.dto.request;

import com.anynomit.apexprepai.enums.Option;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.springframework.cache.annotation.Cacheable;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Cacheable
public class QuestionReq implements Serializable {

    private String question;

    @JsonAlias({"A", "option_a", "optionA"})
    private String optionA;

    @JsonAlias({"B", "option_b", "optionB"})
    private String optionB;

    @JsonAlias({"C", "option_c", "optionC"})
    private String optionC;

    @JsonAlias({"D", "option_d", "optionD"})
    private String optionD;

    private Character correctOption;

    private String explanation;
}