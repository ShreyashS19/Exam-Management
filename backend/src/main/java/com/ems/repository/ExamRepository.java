package com.ems.repository;

import com.ems.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByExamTypeId(Long examTypeId);

    List<Exam> findBySubjectId(Long subjectId);

    List<Exam> findByExamTimePeriodId(Long periodId);
}
