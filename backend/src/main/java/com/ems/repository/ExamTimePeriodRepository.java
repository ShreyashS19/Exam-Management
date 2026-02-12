package com.ems.repository;

import com.ems.entity.ExamTimePeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamTimePeriodRepository extends JpaRepository<ExamTimePeriod, Long> {
}
