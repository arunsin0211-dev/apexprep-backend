package com.anynomit.apexprepai.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "exams")
@Data
@NoArgsConstructor
public class ExamEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    private String fullName;
    @Column(name="icon_Index",updatable=false,unique = true,insertable = false)
    private int iconIdx;
    private String color;
    private int totalQuestions;
    private int duration; // in minutes
    private int totalMarks;
    private int correctMarks;
    private double negativeMarks;

    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubjectEntity> subjects = new ArrayList<>();
}