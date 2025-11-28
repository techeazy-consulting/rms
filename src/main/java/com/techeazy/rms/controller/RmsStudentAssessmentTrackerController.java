package com.techeazy.rms.controller;


import com.techeazy.dms.entity.Response;
import com.techeazy.rms.dto.StudentAssessmentTrackerDto;
import com.techeazy.rms.model.enumeration.StudentAssessmentStatus;
import com.techeazy.rms.service.StudentAssessmentTrackerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rms/student-assessment-tracker")
@RequiredArgsConstructor
public class RmsStudentAssessmentTrackerController {
    private final StudentAssessmentTrackerService trackerService;


    @PostMapping
    public ResponseEntity<Response> createStudentAssessmentTracker(@RequestBody StudentAssessmentTrackerDto dto) {
        StudentAssessmentTrackerDto createdObject = trackerService.create(dto);
        return new ResponseEntity<>(new Response("CREATED", createdObject), HttpStatus.CREATED);
    }

    // this endpoint will be public
    @PostMapping("/student-response")
    public ResponseEntity<Response> createStudentAssessmentTrackerForStudentResponse(
            @RequestBody StudentAssessmentTrackerDto dto,
            @RequestParam(required = true, value = "token") String token
    ) {
        try {
            StudentAssessmentTrackerDto createdObject = trackerService.createForStudentResponse(dto, token);
            return new ResponseEntity<>(new Response("CREATED", createdObject), HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(new Response("Token expired or Invalid Request", e.getMessage()), HttpStatus.UNAUTHORIZED);
        }
    }


    @GetMapping("/check-token")
    public ResponseEntity<Response> isStudentResponseTokenExpired(
            @RequestParam(required = true, value = "token") String token
    ) {
        Boolean isStudentResponseTokenExpired = trackerService.isStudentResponseTokenExpired(token);
        return new ResponseEntity<>(new Response("CHECKED", isStudentResponseTokenExpired), HttpStatus.OK);
    }

    // this endpoint will be public
    @GetMapping("/student-response")
    public ResponseEntity<Response> getStudentAssessmentTrackerForStudentResponse(
            @RequestParam(required = true, value = "token") String token
    ) {
        try {
            List<StudentAssessmentTrackerDto> forStudentResponseByToken = trackerService.getForStudentResponseByToken(token);
            return new ResponseEntity<>(new Response("SUCCESS", forStudentResponseByToken), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new Response("Token expired or Invalid Request", e.getMessage()), HttpStatus.UNAUTHORIZED);
        }
    }

    @PostMapping("/bulk")
    public ResponseEntity<Response> createBulkStudentAssessmentTracker(@RequestBody List<StudentAssessmentTrackerDto> dtoList) {
        List<StudentAssessmentTrackerDto> createdObjectList = trackerService.createBulk(dtoList);
        return new ResponseEntity<>(new Response("CREATED BULK", createdObjectList), HttpStatus.CREATED);
    }


    @GetMapping
    public ResponseEntity<Response> getAllStudentAssessmentTracker(
            @RequestParam(required = false) String classId,
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String participantId,
            @RequestParam(required = false) List<StudentAssessmentStatus> includeStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean isLatestStatus
    ) {
        List<StudentAssessmentTrackerDto> allStudentAssessmentTrackerDtos = trackerService.findAll(classId, studentId, participantId, includeStatus, isLatestStatus);
        return new ResponseEntity<>(new Response("SUCCESS", allStudentAssessmentTrackerDtos), HttpStatus.OK);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Response> updateStudentAssessmentTracker(@PathVariable Long id,
                                                                   @RequestBody StudentAssessmentTrackerDto dto) {
        StudentAssessmentTrackerDto updatedObject = trackerService.update(id, dto);
        return new ResponseEntity<>(new Response("UPDATED", updatedObject), HttpStatus.OK);
    }


    @PutMapping("/upsert")
    public ResponseEntity<Response> upsertStudentAssessmentTracker(@RequestBody StudentAssessmentTrackerDto dto) {
        StudentAssessmentTrackerDto upsertedObject = trackerService.upsert(dto);
        return new ResponseEntity<>(new Response("UPSERTED", upsertedObject), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Response> softDeleteStudentAssessmentTracker(@PathVariable Long id) {
        trackerService.softDelete(id);
        return new ResponseEntity<>(new Response("SOFT DELETED", null), HttpStatus.OK);
    }
}
