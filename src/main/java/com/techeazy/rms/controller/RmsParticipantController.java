package com.techeazy.rms.controller;

import com.techeazy.dms.entity.Response;
import com.techeazy.dms.exception.BadRequestException;
import com.techeazy.rms.dto.InterestStatusCountDto;

import com.techeazy.rms.model.enumeration.ExperienceLevel;
import com.techeazy.rms.model.enumeration.InterestStatus;
import com.techeazy.rms.model.enumeration.PassingYear;
import com.techeazy.rms.service.ParticipantService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/rms/api/participants")
@RequiredArgsConstructor
@Slf4j
public class RmsParticipantController {

    private final ParticipantService participantService;

    @GetMapping
    public ResponseEntity<Response> getAllParticipants(
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) String pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "5", required = false) String pageSize,
            @RequestParam(name = "expLevels", required = false) List<String> expLevels,
            @RequestParam(name = "passingYears", required = false) List<String> passingYears,
            @RequestParam(name = "campaignIds", required = false) List<Long> campaignIds,
            @RequestParam(name = "interestStatus", required = false) List<InterestStatus> interestStatus
    ) {
        log.info("getAllParticipants controller has started ::: {} ", new Date());
        Response response;

        if ((expLevels == null || expLevels.isEmpty()) && (passingYears == null || passingYears.isEmpty())
                 && (campaignIds == null || campaignIds.isEmpty()) && (interestStatus == null || interestStatus.isEmpty())) {
            response = participantService.getAllParticipants(stringToNumber(pageNumber), stringToNumber(pageSize));
        } else {
            response = participantService.getParticipantsByFilter(stringToNumber(pageNumber), stringToNumber(pageSize),
                    expLevels, passingYears, campaignIds,interestStatus);
        }
        log.info("getAllParticipants controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{emailId}")
    public ResponseEntity<Response> getParticipantByEmailId(@PathVariable String emailId) {
        log.info("getParticipantByEmailId controller has started ::: {} ", new Date());
        Response response = participantService.getParticipantByEmailId(emailId);
        log.info("getParticipantByEmailId controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/download")
    public ResponseEntity<Response> downloadAllParticipantsInCSV(
            HttpServletResponse response,
            @RequestParam(value = "campaignIds", required = false) List<Long> campaignIds,
            @RequestParam(value = "interestStatus", required = false) List<InterestStatus> interestStatus
            ) {
        log.info("downloadAllParticipantsInCSV controller has started ::: {} ", new Date());
        Response appResponse = participantService.downloadParticipantsInCSV(response,campaignIds, interestStatus);
        log.info("downloadAllParticipantsInCSV controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(appResponse, HttpStatus.OK);
    }

    @GetMapping("/passing-year")
    public ResponseEntity<Response> getPassingYear() {
        log.info("getPassingYear controller has started ::: {} ", new Date());
        List<String> passingYears = new ArrayList<>();
        for (PassingYear year : PassingYear.values()) {
            passingYears.add(year.getDisplayName());
        }
        log.info("getPassingYear controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(new Response("SUCCESS", passingYears), HttpStatus.OK);
    }

    @GetMapping("/exp-level")
    public ResponseEntity<Response> getExpLevel() {
        log.info("getExpLevel controller has started ::: {} ", new Date());
        List<String> expLevels = new ArrayList<>();
        for (ExperienceLevel experienceLevel : ExperienceLevel.values()) {
            expLevels.add(experienceLevel.getDisplayName());
        }
        log.info("getExpLevel controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(new Response("SUCCESS", expLevels), HttpStatus.OK);
    }

    @PostMapping("/create-student/{campaignName}")
    public ResponseEntity<Response> createBulkStudent(
            @PathVariable String campaignName,
            @RequestParam(name = "className", required = false) String className,
            @RequestParam(name = "classId", required = false) String classId) {
        if (className == null && classId == null) {
            return new ResponseEntity<>(new Response("FAILED :: Please provide class name or class id", null), HttpStatus.BAD_REQUEST);
        } else {
            participantService.createBulkStudentByCampaignName(campaignName, classId, className);
            return new ResponseEntity<>(new Response("SUCCESS", null), HttpStatus.CREATED);
        }
    }

    @GetMapping("/interest-count")
    public ResponseEntity<Response> getInterestCount(
            @RequestParam(value = "startDate", required = false) LocalDate startDate,
            @RequestParam(value  ="endDate", required = false) LocalDate endDate
    ) {
        List<InterestStatusCountDto> interestStatusCount = participantService.getInterestStatusCount(startDate, endDate);
        return new ResponseEntity<>(new Response("SUCCESS" ,interestStatusCount), HttpStatus.OK);
    }
    private int stringToNumber(String str) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            throw new BadRequestException("Invalid Number Format in query params");
        }
    }

}
