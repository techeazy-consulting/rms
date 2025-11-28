package com.techeazy.rms.service.impl;

import com.techeazy.rms.dto.DecodedStudentResponseToken;
import com.techeazy.rms.dto.StudentAssessmentTrackerDto;
import com.techeazy.rms.mapper.StudentAssessmentTrackerMapper;
import com.techeazy.rms.model.StudentAssessmentTracker;
import com.techeazy.rms.model.enumeration.StudentAssessmentStatus;
import com.techeazy.rms.repository.StudentAssessmentTrackerRepository;
import com.techeazy.rms.service.StudentAssessmentTrackerService;
import com.techeazy.rms.specification.StudentAssessmentTrackerSpecification;
import com.techeazy.rms.util.StudentResponseTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentAssessmentTrackerServiceImpl implements StudentAssessmentTrackerService {

    private final StudentAssessmentTrackerRepository studentAssessmentTrackerRepository;
    private final StudentAssessmentTrackerMapper studentAssessmentTrackerMapper;
    private final StudentResponseTokenUtil studentResponseTokenUtil;

    @Override
    public StudentAssessmentTrackerDto create(StudentAssessmentTrackerDto dto) {
        try {
            StudentAssessmentTracker entity = studentAssessmentTrackerMapper.toEntity(dto);
            return studentAssessmentTrackerMapper.toDto(studentAssessmentTrackerRepository.save(entity));
        } catch (Exception e) {
            log.error("Error creating student assessment tracker: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating student assessment tracker: " + e.getMessage());
        }

    }

    @Override
    public StudentAssessmentTrackerDto createForStudentResponse(StudentAssessmentTrackerDto dto, String token) {
        try {
            DecodedStudentResponseToken decodedStudentResponseToken = studentResponseTokenUtil.decodeToken(token);
            StudentAssessmentTracker entity = studentAssessmentTrackerMapper.toEntity(dto);
            entity.setStudentId(decodedStudentResponseToken.studentId());
            entity.setClassId(decodedStudentResponseToken.classId());
            entity.setParticipantId(decodedStudentResponseToken.participantId());
            entity.setStudentAssessmentTrackerName(decodedStudentResponseToken.trackerName());
            entity.setStatus(StudentAssessmentStatus.SUBMITTED);
            return studentAssessmentTrackerMapper.toDto(studentAssessmentTrackerRepository.save(entity));
        } catch (Exception e) {
            log.error("Error creating student assessment tracker for student response: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating student assessment tracker for student response: " + e.getMessage());
        }
    }

    @Override
    public Boolean isStudentResponseTokenExpired(String token) {
            return studentResponseTokenUtil.isTokenExpired(token);
    }

    @Override
    public List<StudentAssessmentTrackerDto> getForStudentResponseByToken(String token) {
        try {
            DecodedStudentResponseToken decodedStudentResponseToken = studentResponseTokenUtil.decodeToken(token);
            String classId = decodedStudentResponseToken.classId();
            String studentId = decodedStudentResponseToken.studentId();
            String participantId = decodedStudentResponseToken.participantId() == null ? null : String.valueOf(decodedStudentResponseToken.participantId());
            return this.findAll(classId, studentId, participantId, null, false);
        } catch (Exception e) {
            log.error("Error fetching student assessment tracker for student response: {}", e.getMessage(), e);
            throw new RuntimeException("Error fetching student assessment tracker for student response: " + e.getMessage());
        }
    }

    @Override
    public List<StudentAssessmentTrackerDto> createBulk(List<StudentAssessmentTrackerDto> dtoList) {
        try {
            List<StudentAssessmentTracker> entities = studentAssessmentTrackerMapper.toEntityList(dtoList);

            List<StudentAssessmentTracker> savedStudentAssessmentTrackers = studentAssessmentTrackerRepository.saveAll(entities);

            return studentAssessmentTrackerMapper.toDtoList(savedStudentAssessmentTrackers);
        } catch (Exception e) {
            log.error("Error creating bulk student assessment trackers: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating bulk student assessment trackers: " + e.getMessage());
        }
    }

    @Override
    public List<StudentAssessmentTrackerDto> findAll(
            String classId,
            String studentId,
            String participantId,
            List<StudentAssessmentStatus> includeStatus,
            Boolean isLatestStatus
    ) {
        try {
            Specification<StudentAssessmentTracker> spec = Specification
                    .where(StudentAssessmentTrackerSpecification.isNotDeleted())
                    .and(StudentAssessmentTrackerSpecification.orderByTimestamps())
                    .and(StudentAssessmentTrackerSpecification.distinct());


            Specification<StudentAssessmentTracker> mainSpec = null;

            // (classId AND studentId)
            if (classId != null && !classId.isEmpty()) {
                mainSpec = StudentAssessmentTrackerSpecification.hasClassId(classId)
                        .and(StudentAssessmentTrackerSpecification.hasStudentId(studentId));
            }

            // participantId
            if (participantId != null && !participantId.isEmpty()) {
                Specification<StudentAssessmentTracker> participantSpec =
                        StudentAssessmentTrackerSpecification.hasParticipantId(participantId);

                mainSpec = (mainSpec == null)
                        ? participantSpec
                        : mainSpec.or(participantSpec);
            }

            if (mainSpec != null) {
                spec = spec.and(mainSpec);
            }

            if (includeStatus != null && !includeStatus.isEmpty()) {
                spec = spec.and(StudentAssessmentTrackerSpecification.interestStatusIn(includeStatus));
            }

            List<StudentAssessmentTracker> trackers = studentAssessmentTrackerRepository.findAll(spec);

            if (Boolean.TRUE.equals(isLatestStatus)) {
                trackers = getRecentStatusRecordForEveryStudentId(trackers);
            }

            return studentAssessmentTrackerMapper.toDtoList(trackers);

        } catch (Exception e) {
            log.error("Error fetching student assessment trackers: {}", e.getMessage(), e);
            throw new RuntimeException("Error fetching student assessment trackers " + e.getMessage());
        }
    }


    @Override
    public StudentAssessmentTrackerDto update(Long id, StudentAssessmentTrackerDto updatedDto) {
        try {
            StudentAssessmentTracker existing = studentAssessmentTrackerRepository.findByStudentAssessmentTrackerIdAndDeleteDateIsNull(id)
                    .orElseThrow(() -> new RuntimeException("Tracker not found"));

            StudentAssessmentTracker updatedEntity = studentAssessmentTrackerMapper.toEntity(updatedDto);

            // update fields
            studentAssessmentTrackerMapper.updateClassStudent(updatedEntity, existing);

            return studentAssessmentTrackerMapper.toDto(studentAssessmentTrackerRepository.save(existing));
        } catch (Exception e) {
            log.error("Error updating student assessment tracker with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error updating student assessment tracker with id: " + id, e);
        }
    }

    @Override
    public StudentAssessmentTrackerDto upsert(StudentAssessmentTrackerDto dto) {
        try {
            if (dto.getStudentAssessmentTrackerId() != null) {
                return update(dto.getStudentAssessmentTrackerId(), dto);
            } else {
                return create(dto);
            }
        } catch (Exception e) {
            log.error("Error upserting student assessment tracker: {}", e.getMessage(), e);
            throw new RuntimeException("Error upserting student assessment tracker: " + e.getMessage());
        }
    }

    @Override
    public void softDelete(Long id) {
        try {
            StudentAssessmentTracker tracker = studentAssessmentTrackerRepository.findByStudentAssessmentTrackerIdAndDeleteDateIsNull(id)
                    .orElseThrow(() -> new RuntimeException("Tracker not found"));
            tracker.setDeleteDate(LocalDate.now());
            studentAssessmentTrackerRepository.save(tracker);
        } catch (Exception e) {
            log.error("Error soft deleting student assessment tracker with id {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error soft deleting student assessment tracker with id: " + id, e);
        }
    }

    private List<StudentAssessmentTracker> getRecentStatusRecordForEveryStudentId(List<StudentAssessmentTracker> allRecords) {
        return allRecords.stream()
                .collect(Collectors.groupingBy(
                        StudentAssessmentTracker::getStudentId,
                        Collectors.maxBy(Comparator.comparing(StudentAssessmentTracker::getTimestamps))
                ))
                .values()
                .stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

}
