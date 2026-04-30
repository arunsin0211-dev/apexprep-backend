package com.anynomit.apexprepai.repo;

import com.anynomit.apexprepai.Entity.QuestionEntity;
import com.anynomit.apexprepai.enums.Difficulty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuestionRepo extends JpaRepository<QuestionEntity, UUID> {


    @Query(value = """ 
        SELECT * FROM question_bank q
        WHERE q.exam_id = :examId
        AND q.subject_id = :subjectId
        AND q.difficulty = :difficulty
        ORDER BY RAND()
        LIMIT :questionSize """, nativeQuery = true)
    List<QuestionEntity> findRandomQuestions(UUID examId, UUID subjectId, String difficulty, int questionSize);


    @Query(value = """
        SELECT * FROM question_bank q
        WHERE q.exam_id = :examId
        AND q.difficulty = :difficulty
        ORDER BY RAND()
        LIMIT :questionSize """, nativeQuery = true)
    List<QuestionEntity> findRandomQuestions(UUID examId, String difficulty, int questionSize);

}