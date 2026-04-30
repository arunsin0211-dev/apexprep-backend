package com.anynomit.apexprepai.repo;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.anynomit.apexprepai.Entity.SubjectEntity;

@Repository
public interface SubjectRepo extends JpaRepository<SubjectEntity, UUID> {
    List<SubjectEntity> findByExamId(UUID examId);
}
