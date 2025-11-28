package com.techeazy.rms.repository;


import com.techeazy.rms.model.StudentAssessmentTracker;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentAssessmentTrackerRepository extends JpaRepository<StudentAssessmentTracker, JpaSpecificationExecutor<StudentAssessmentTracker>>
{
    List<StudentAssessmentTracker> findAll(Specification specification);
    Optional<StudentAssessmentTracker> findByStudentAssessmentTrackerIdAndDeleteDateIsNull(Long id);
    List<StudentAssessmentTracker> findByClassIdAndDeleteDateIsNull(String classId);
}
