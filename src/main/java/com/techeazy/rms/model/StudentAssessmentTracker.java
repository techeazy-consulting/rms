package com.techeazy.rms.model;

import com.techeazy.dms.config.tenant.TenantContext;
import com.techeazy.dms.entity.TechEazy;
import com.techeazy.dms.entity.enumeration.LoggedInUserName;
import com.techeazy.rms.model.enumeration.AssessmentTrackerEntity;
import com.techeazy.rms.model.enumeration.StudentAssessmentStatus;
import com.techeazy.rms.model.enumeration.StudentResponseType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "rms_student_assessment_tracker")
@Setter
@Getter
@ToString
@NoArgsConstructor
public class StudentAssessmentTracker extends TechEazy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_assessment_tracker_id")
    private Long studentAssessmentTrackerId;

    @Column(name = "student_assessment_tracker_name")
    private String studentAssessmentTrackerName;

    @Column(name = "participant_id")
    private Long participantId;

    // this field is multi-usable, can be campaignId, classId, certificateId
    @Column(name = "class_id")
    private String classId;

    @Column(name = "student_id")
    private String studentId;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StudentAssessmentStatus status;

    @Column(name = "comment",length=5000)
    private String comment;

    @Column(name = "assist_by")
    private String assistBy;

    @Column(name = "timestamps")
    @CreationTimestamp
    private LocalDateTime timestamps;

    @Column(name = "tracker_entity")
    @Enumerated(EnumType.STRING)
    private AssessmentTrackerEntity trackerEntity = AssessmentTrackerEntity.CLASS;

    @Column(name = "student_response", length = 1000)
    private String studentResponse;

    @Column(name = "student_response_type")
    @Enumerated(EnumType.STRING)
    private StudentResponseType studentResponseType;


    @PrePersist
    public void assignCreateDate() {
        this.setCreateDate(LocalDate.now());
        this.assistBy = Objects.isNull(TenantContext.getCurrentTenant()) ? LoggedInUserName.UNAUTHORIZED.name() : TenantContext.getCurrentTenant().getUsername();
    }

    public StudentAssessmentTracker(
            String studentAssessmentTrackerName,
            Long participantId,
            String classId,
            String studentId,
            StudentAssessmentStatus status,
            AssessmentTrackerEntity trackerEntity
    ) {
        this.studentAssessmentTrackerName = studentAssessmentTrackerName;
        this.participantId = participantId;
        this.classId = classId;
        this.studentId = studentId;
        this.status = status;
        this.trackerEntity = trackerEntity;

    }
}
