package com.techeazy.rms.service;



import com.techeazy.rms.dto.StudentAssessmentTrackerDto;
import com.techeazy.rms.model.enumeration.StudentAssessmentStatus;

import java.util.List;

public interface StudentAssessmentTrackerService {
    StudentAssessmentTrackerDto create(StudentAssessmentTrackerDto dto);

    Boolean isStudentResponseTokenExpired(String token);

    StudentAssessmentTrackerDto createForStudentResponse(StudentAssessmentTrackerDto dto, String token);

    List<StudentAssessmentTrackerDto> getForStudentResponseByToken(String token);

    List<StudentAssessmentTrackerDto> createBulk(List<StudentAssessmentTrackerDto> dtoList);

    List<StudentAssessmentTrackerDto> findAll(
            String classId,
            String studentId,
            String participantId,
            List<StudentAssessmentStatus> includeStatus,
            Boolean isLatestStatus);

    StudentAssessmentTrackerDto update(Long id, StudentAssessmentTrackerDto dto);

    StudentAssessmentTrackerDto upsert(StudentAssessmentTrackerDto dto); // upsert = create or update

    void softDelete(Long id);
}
