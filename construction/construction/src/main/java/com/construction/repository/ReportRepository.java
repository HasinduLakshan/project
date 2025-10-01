package com.construction.repository;

import com.construction.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByUserUserId(Long userId);
    List<Report> findByGeneratedByUserId(Long generatorId);
}