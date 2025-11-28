package com.techeazy.rms.specification;


import com.techeazy.rms.model.StudentAssessmentTracker;
import com.techeazy.rms.model.enumeration.StudentAssessmentStatus;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class StudentAssessmentTrackerSpecification {
    // Specification for filtering by careerStages
    public static Specification<StudentAssessmentTracker> hasClassId(String classId) {
        return (root, query, criteriaBuilder) ->
                classId == null || classId.isEmpty()
                        ? null
                        : criteriaBuilder.equal(root.get("classId"), classId);
    }

    // Specification for filtering by careerStages
    public static Specification<StudentAssessmentTracker> hasStudentId(String studentId) {
        return (root, query, criteriaBuilder) ->
                studentId == null || studentId.isEmpty()
                        ? null
                        : criteriaBuilder.equal(root.get("studentId"), studentId);
    }

    // Specification for filtering by participantId
    public static Specification<StudentAssessmentTracker> hasParticipantId(String participantId) {
        return (root, query, criteriaBuilder) ->
                participantId == null || participantId.isEmpty()
                        ? null
                        : criteriaBuilder.equal(root.get("participantId"), participantId);
    }

    // Specification for ordering by timestamps
    public static Specification<StudentAssessmentTracker> orderByTimestamps() {
        return (root, query, cb) -> {
            if (query != null) {
                query.orderBy(cb.desc(root.get("timestamps")));
            }
            return cb.conjunction();
        };
    }


    // Specification for status
    public static Specification<StudentAssessmentTracker> interestStatusIn(List<StudentAssessmentStatus> includeStatus) {
        return (root, query, criteriaBuilder) ->
                root.get("status").in(includeStatus);
    }

    // Specification for filtering by latest status (get only the latest status record)
    public static Specification<StudentAssessmentTracker> isLatestStatus(Boolean isLatestStatus) {
        return (root, query, criteriaBuilder) -> {
            if (isLatestStatus == null || !isLatestStatus) {
                return null; // No filter if isLatestStatus is null or false
            }
            // Assuming you have a field to determine the latest status, e.g., a timestamp or version
            return criteriaBuilder.isTrue(root.get("isLatest")); // Adjust this based on your model
        };
    }

    // Specification for deleteDate being null
    public static Specification<StudentAssessmentTracker> isNotDeleted() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isNull(root.get("deleteDate"));
    }

    // Specification for distinct results
    public static Specification<StudentAssessmentTracker> distinct() {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return null;
        };
    }
}
