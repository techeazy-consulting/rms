package com.techeazy.rms.dto;

import com.techeazy.rms.model.enumeration.AssessmentTrackerEntity;
import com.techeazy.rms.model.enumeration.StudentAssessmentStatus;
import com.techeazy.rms.model.enumeration.StudentResponseType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class StudentAssessmentTrackerDto {
    private String studentAssessmentTrackerName;
    private Long studentAssessmentTrackerId;
    private Long participantId ;
    private String classId;
    private String studentId;
    private StudentAssessmentStatus status;
    private String comment;
    private String assistBy;
    private LocalDateTime timestamps;
    private AssessmentTrackerEntity trackerEntity;
    private String studentResponse;
    private StudentResponseType studentResponseType;

    public StudentAssessmentTrackerDto(
            String studentAssessmentTrackerName,
            Long participantId,
            String classId,
            String studentId,
            StudentAssessmentStatus status,
            AssessmentTrackerEntity trackerEntity) {
        this.studentAssessmentTrackerName = studentAssessmentTrackerName;
        this.participantId = participantId;
        this.classId= classId;
        this.studentId = studentId;
        this.status = status;
        this.trackerEntity = trackerEntity;
    }
}
