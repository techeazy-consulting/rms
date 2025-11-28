package com.techeazy.rms.mapper;


import com.techeazy.rms.dto.StudentAssessmentTrackerDto;
import com.techeazy.rms.model.StudentAssessmentTracker;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StudentAssessmentTrackerMapper {

    // Define mapping methods here, e.g.:
     StudentAssessmentTrackerDto toDto(StudentAssessmentTracker entity);
     StudentAssessmentTracker toEntity(StudentAssessmentTrackerDto dto);
     List<StudentAssessmentTrackerDto> toDtoList(List<StudentAssessmentTracker> entities);
     List<StudentAssessmentTracker> toEntityList(List<StudentAssessmentTrackerDto> dtos);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateClassStudent(StudentAssessmentTracker updatedStudentAssessmentTracker, @MappingTarget StudentAssessmentTracker studentAssessmentTrackerToBeUpdated);
        // This method will ignore null values when updating the entity;
}
