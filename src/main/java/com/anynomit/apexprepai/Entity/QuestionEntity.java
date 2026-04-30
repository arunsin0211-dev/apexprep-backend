package com.anynomit.apexprepai.Entity;

import com.anynomit.apexprepai.enums.Difficulty;
import com.anynomit.apexprepai.enums.Option;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "question_bank",
        indexes = {
                @Index(name = "idx_question_exam", columnList = "exam_id"),
                @Index(name = "idx_question_subject", columnList = "subject_id"),
                @Index(name = "idx_exam_difficulty", columnList = "exam_id, difficulty"),
                @Index(name = "idx_exam_subject_difficulty",columnList = "exam_id, subject_id, difficulty")
        }
)
@Data
@NoArgsConstructor
public class QuestionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID exam_id;
    @Column(nullable = false)
    private UUID subject_id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String question;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String optionA;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String optionB;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String optionC;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String optionD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Option correctAnswer;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    private boolean verified;

}