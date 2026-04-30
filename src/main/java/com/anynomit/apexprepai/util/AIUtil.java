package com.anynomit.apexprepai.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@Slf4j
@RequiredArgsConstructor
public class AIUtil {

    public String generatePrompt(String exam, String subject, String difficulty, int size){

        String base = StringUtils.hasText(subject)
                ? String.format("Generate %d %s level multiple-choice questions for %s exam from subject %s.",(int) Math.floor(size  * 1.2) ,difficulty,exam,subject)
                : String.format("Generate %d %s level multiple-choice questions for %s exam.",(int) Math.floor(size * 1.2),difficulty,exam);

        return base + """
            Rules:
            - Questions must match real exam pattern (IBPS/SSC/UPSC style)
            - Avoid repetition
            - Mix conceptual, factual, tricky questions
            - Include question from previous years exam and reputed sources 
            - If any field need any html snippet use HTML String wrapped in "" as string.
            - for extra-spacing in any field use &nbsp;
            - few of questions can be previous year questions
            - the questions should strictly be from topics of exam and subject
            - Explanation must justify correct answer
            
            Output JSON format ONLY:
            [
             {
               "question": STRING,
               "optionA": STRING,
               "optionB": STRING,
               "optionC": STRING,
               "optionD": STRING,
               "correctOption": CHARACTER,   'A' / 'B' / 'C' / 'D'
               "explanation": STRING
             }
            ]
            
            STRICT:
            - No markdown
            - No extra text
            - Valid JSON only
            - No Extra character or field
            """;
    }
}
