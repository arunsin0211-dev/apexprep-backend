package com.anynomit.apexprepai.repo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.anynomit.apexprepai.Entity.ExamEntity;

@Repository
public interface ExamRepo extends JpaRepository<ExamEntity, UUID> {

    // JOIN FETCH ensures subjects are loaded in the same query as Exams
    @Query("SELECT DISTINCT e FROM ExamEntity e LEFT JOIN FETCH e.subjects")
    List<ExamEntity> findAllWithSubjects();

    // Avoid using getReferenceById in the service if you need the subjects immediately;
    // use a fetch join instead to avoid a second query when accessing subjects.
    @Query("SELECT e FROM ExamEntity e LEFT JOIN FETCH e.subjects WHERE e.id = :id")
    Optional<ExamEntity> findByIdWithSubjects(@Param("id") UUID id);
}