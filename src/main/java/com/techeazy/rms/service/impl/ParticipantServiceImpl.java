package com.techeazy.rms.service.impl;

import com.opencsv.CSVWriter;
import com.techeazy.dms.config.tenant.TenantContext;
import com.techeazy.dms.config.tenant.TenantInfo;
import com.techeazy.dms.dto.ClassStudentDtoRMS;
import com.techeazy.dms.entity.PaginationResponse;
import com.techeazy.dms.entity.Response;
import com.techeazy.dms.exception.BadRequestException;
import com.techeazy.dms.service.DmsClassStudentService;
import com.techeazy.rms.dto.InterestStatusCountDto;
import com.techeazy.rms.dto.ParticipantDto;
import com.techeazy.rms.mapper.ParticipantMapper;
import com.techeazy.rms.model.Campaign;
import com.techeazy.rms.model.Participant;
import com.techeazy.rms.model.enumeration.InterestStatus;
import com.techeazy.rms.model.enumeration.ParticipantField;
import com.techeazy.rms.repository.CampaignRepository;
import com.techeazy.rms.repository.ParticipantRepository;
import com.techeazy.rms.repository.ParticipantRepositoryCustom;
import com.techeazy.rms.service.CSVService;
import com.techeazy.rms.service.ParticipantService;
import com.techeazy.rms.specification.ParticipantSpecifications;
import com.techeazy.rms.service.GoogleSheetsManager;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
public class ParticipantServiceImpl implements ParticipantService {

    private final ParticipantRepository participantRepository;
    private final ParticipantRepositoryCustom participantRepositoryCustom;
    private final CSVService csvService;
    private final GoogleSheetsManager googleSheetsManager;
    private final CampaignRepository campaignRepository;
    private final DmsClassStudentService dmsClassStudentService;


    @Override
    @Transactional
    public Response getParticipantsByFilter(int pageNumber, int pageSize, List<String> expLevels, List<String> passingYears, List<Long> campaignIds, List<InterestStatus> interestStatus) {

        log.info("getParticipantsByFilter service has started ::: {} ", new Date());
        PaginationResponse paginationResponse;

        try {
            Pageable pageable = PageRequest.of(pageNumber, pageSize);

            Specification<Participant> spec = Specification.where(
                            ParticipantSpecifications.hasCareerStages(expLevels))
                    .and(ParticipantSpecifications.hasPassingYears(passingYears));


            if (campaignIds != null && !campaignIds.isEmpty()) {
                List<String> campaignIdString = campaignIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.toList());
                spec =  spec.and(ParticipantSpecifications.hasAnyCampaignId(campaignIdString));
            }

            if(interestStatus != null && !interestStatus.isEmpty()) {
                spec = spec.and(ParticipantSpecifications.interestStatusIn(interestStatus));
            }

            Page<Participant> filteredParticipants = participantRepository.findAll(spec, pageable);

            paginationResponse = this.getPaginationResponse(filteredParticipants);
        } catch (Exception e) {
            log.error("Error in getParticipantsByFilter service ::: ", e);
            throw new RuntimeException(e.getMessage());
        }

        log.info("getParticipantsByFilter service has ended ::: {} ", new Date());
        return new Response("Filtered participants fetched successfully", paginationResponse);
    }

    @Override
    public void createBulkStudentByCampaignName(String campaignName, String classId, String className) {
        campaignName = campaignName.trim();
        try {
            Optional<Campaign> optionalCampaign = campaignRepository.findByCampaignName(campaignName);
            if (optionalCampaign.isEmpty()) {
                throw new BadRequestException("Campaign not found " + campaignName);
            }
            String campaignId = optionalCampaign.get().getId().toString();
            List<Participant> allParticipants = this.getAllParticipantByCampaignId(campaignId);

            List<ClassStudentDtoRMS> classStudentDtoRMS = new ArrayList<>();
            for (Participant participant : allParticipants) {
                ClassStudentDtoRMS studentDtoRMS = new ClassStudentDtoRMS();
                studentDtoRMS.setStudentName(participant.getName());
                studentDtoRMS.setEmail(participant.getParticipantEmail());
                studentDtoRMS.setContactNumber(participant.getMobile());
                classStudentDtoRMS.add(studentDtoRMS);
            }
            dmsClassStudentService.createBulkStudent(classStudentDtoRMS, classId, className);
        } catch (BadRequestException e) {
            throw new BadRequestException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public void createParticipantByCsv(Campaign campaign, MultipartFile file) {
        try {
            List<Map<ParticipantField, String>> maps = csvService.parseCampaignCsv(file);

            // Step 1: Collect all emails
            List<String> emails = maps.stream()
                    .map(map -> map.get(ParticipantField.PARTICIPANT_EMAIL))
                    .collect(Collectors.toList());

            // Step 2: Get existing participants
            List<Participant> existingParticipants = participantRepository.findByParticipantEmailIn(emails);
            Map<String, Participant> existingMap = existingParticipants.stream()
                    .collect(Collectors.toMap(
                            Participant::getParticipantEmail,
                            p -> p,
                            (existing, duplicate) -> duplicate // overwrite with latest
                    ));

            List<Participant> participantsToSave = new ArrayList<>();

            for (Map<ParticipantField, String> map : maps) {
                String email = map.get(ParticipantField.PARTICIPANT_EMAIL);
                Participant participant = existingMap.getOrDefault(email, new Participant());

                boolean isNew = !existingMap.containsKey(email);

                if (isNew) {
                    participant.setParticipantEmail(email);
                    participant.setCampaignAppeared(campaign.getId().toString());
                } else {
                    String existingCampaigns = participant.getCampaignAppeared();
                    String updatedCampaigns = existingCampaigns + "," + campaign.getId().toString();
                    participant.setCampaignAppeared(updatedCampaigns);
                }

                // Common updates
                updateParticipantDetails(participant, map);

                participantsToSave.add(participant);
            }

            // Step 3: Save all
            participantRepository.saveAll(participantsToSave);

        } catch (Exception e) {
            throw new RuntimeException("Error while processing CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public Response getAllParticipants(int pageNumber, int pageSize) {
        log.info("getAllParticipants service  has started ::: {} ", new Date());
        PaginationResponse paginationResponse;
        try {
            Pageable pageable = PageRequest.of(pageNumber, pageSize);
            Page<Participant> allPagableParticipants = participantRepository.findAll(pageable);
            paginationResponse = this.getPaginationResponse(allPagableParticipants);
        } catch (Exception e) {
            log.info("Error in getAllParticipants service  ::: {} ", e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }
        log.info("getAllParticipants service  has ended ::: {} ", new Date());
        return new Response("All Participants fetched successfully", paginationResponse);
    }


    public List<Participant> getAllParticipantByCampaignId(String campaignId) {
        return participantRepository.findAll(
                Specification.where(ParticipantSpecifications.hasCampaignId(campaignId))
        );
    }


    @Override
    public Response getParticipantByEmailId(String emailId) {
        log.info("getParticipantByEmailId service  has started ::: {} ", new Date());
        ParticipantDto participantDto;
        try {
            Optional<Participant> participant = participantRepository.findById(emailId);
            if ((participant.isPresent())) {
                participantDto = ParticipantMapper.INSTANCE.participantToParticipantDto(participant.get());
                //this.setImageAndCampaignNameInParticipants(participantDto);
            } else {
                throw new BadRequestException("Participant Not Found for emailId : " + emailId);
            }
        } catch (BadRequestException e) {
            log.info("Error in getParticipantByEmailId service  ::: {} ", e.getMessage());
            e.printStackTrace();
            throw new BadRequestException(e.getMessage());
        } catch (Exception e) {
            log.info("Error in getParticipantByEmailId service  ::: {} ", e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e.getMessage());
        }

        log.info("getParticipantByEmailId service  has ended ::: {} ", new Date());
        return new Response("Participant fetched successfully", participantDto);
    }


    @Override
    public List<Participant> getParticipantByCampaignIds(List<String> campaignIds) {
        List<InterestStatus> interestStatuses = Arrays.asList(InterestStatus.INITIAL_INTEREST, InterestStatus.INTERESTED);
        Specification<Participant> spec = Specification.where(
                        ParticipantSpecifications.hasAnyCampaignId(campaignIds))
                .and(ParticipantSpecifications.isNotDeleted())
                .and(ParticipantSpecifications.interestStatusIn(interestStatuses));

        return participantRepository.findAll(spec);
    }

    @Transactional(readOnly = true)
    public Response downloadParticipantsInCSV(HttpServletResponse response, List<Long> campaignIds, List<InterestStatus> interestStatus) {

        log.info("downloadParticipantsInCSV service has started ::: {}", new Date());

        Specification<Participant> spec = Specification.where(ParticipantSpecifications.isNotDeleted());

        if (campaignIds != null && !campaignIds.isEmpty()) {
            List<String> campaignIdsString = campaignIds.stream()
                    .map(String::valueOf)
                    .toList();
            spec = spec.and(ParticipantSpecifications.hasAnyCampaignId(campaignIdsString));
        }

        if (interestStatus != null && !interestStatus.isEmpty()) {
            spec = spec.and(ParticipantSpecifications.interestStatusIn(interestStatus));
        }

        // Set the response type to CSV
        response.setContentType("text/csv");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=participants.csv";
        response.setHeader(headerKey, headerValue);

        try (
                // Use try-with-resources to ensure resources are closed properly
                PrintWriter writer = response.getWriter();
                CSVWriter csvWriter = new CSVWriter(writer)
        ) {
            // Get data from the database
            List<Participant> allParticipants = participantRepository.findAll(spec); // Fetch data from DB

            // Write CSV header
            String[] csvHeader = {"name", "email", "mobileNo", "participantId"};
            csvWriter.writeNext(csvHeader);

            // Write data rows
            for (Participant participant : allParticipants) {
                String[] dataRow = {
                        String.valueOf(participant.getName()),       // Participant's name
                        String.valueOf(participant.getParticipantEmail()),  // Participant's email
                        String.valueOf(participant.getMobile()),   // Participant's mobile number
                        String.valueOf(participant.getParticipantId()) // Participant's ID
                };
                csvWriter.writeNext(dataRow);
            }

            log.info("downloadParticipantsInCSV service has ended ::: {}", new Date());
            return new Response("CSV created Successfully", null);

        } catch (Exception e) {
            log.error("Unexpected error in downloadParticipantsInCSV service ::: {}", e.getMessage());
            throw new RuntimeException("Error writing CSV: " + e.getMessage());
        }
    }

    @Async
    public void saveParticipantInDBService(TenantInfo currentTenant) {
        log.info("**** saveParticipantInDBService SCHEDULER **** has started ::: {} ", new Date());

        try {
            List<Campaign> campaigns = campaignRepository.findAll();

            for (Campaign campaign : campaigns) {
                if (campaign.getGoogleSheetLink() == null) {
                    continue;
                }
                Long campaignId = campaign.getId();
                String googleSheetLink = campaign.getGoogleSheetLink();
                String extractedSheetId = this.extractSheetId(googleSheetLink);
                String sheetRange = "Sheet1!A2:Z";
                log.info("Processing Campaign ID: {}, Sheet ID: {}", campaignId, extractedSheetId);

                try {
                    List<Map<String, Object>> formattedSheetData = googleSheetsManager.getFormattedSheetData(extractedSheetId, sheetRange);

                    if (formattedSheetData != null && !formattedSheetData.isEmpty()) {
                        // Step 1: Extract all emails
                        List<String> emailsFromSheet = formattedSheetData.stream()
                                .map(record -> record.get(ParticipantField.PARTICIPANT_EMAIL.getHeaderName()).toString())
                                .collect(Collectors.toList());

                        // Step 2: Fetch existing participants
                        List<Participant> existingParticipants = participantRepository.findByParticipantEmailIn(emailsFromSheet);
                        Map<String, Participant> participantMap = existingParticipants.stream()
                                .collect(Collectors.toMap(
                                        Participant::getParticipantEmail,
                                        p -> p,
                                        (existing, duplicate) -> duplicate // overwrite with latest
                                ));

                        List<Participant> participantsToSave = new ArrayList<>();

                        // Step 3: Prepare list to save
                        for (Map<String, Object> record : formattedSheetData) {
                            String email = record.get(ParticipantField.PARTICIPANT_EMAIL.getHeaderName()).toString();
                            Participant participant = participantMap.getOrDefault(email, new Participant());

                            boolean isNew = !participantMap.containsKey(email);

                            if (isNew) {
                                participant.setParticipantEmail(email);
                                participant.setCampaignAppeared(campaignId.toString());
                            } else {
                                String existingCampaigns = participant.getCampaignAppeared();
                                if (!checkCampaignIdExists(campaignId, existingCampaigns)) {
                                    String updatedCampaigns = handleCampaignIds(campaignId, existingCampaigns);
                                    participant.setCampaignAppeared(updatedCampaigns);
                                }
                            }
                            updateParticipants(participant, record);

                            participantsToSave.add(participant);
                        }

                        // Step 4: Batch save
                        try {
                            participantRepository.saveAll(participantsToSave);
                        } catch (Exception e) {
                            log.error("Error while batch saving participants for campaign: {}. Error: {}", campaign.getCampaignName(), e.getMessage());
                            // Optional: retry individual saves to find the problematic one
                            for (Participant participant : participantsToSave) {
                                try {
                                    participantRepository.save(participant);
                                } catch (Exception ex) {
                                    log.error("Failed to save participant: {} in campaign: {}. Error: {}", participant.getParticipantEmail(), campaign.getCampaignName(), ex.getMessage());
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("Error while processing campaign ID: {} - {}", campaignId, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Global error in saveParticipantInDBService: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }

        log.info("**** saveParticipantInDBService SCHEDULER **** has ended ::: {} ", new Date());
    }

    @Override
    public List<InterestStatusCountDto> getInterestStatusCount(LocalDate startDate, LocalDate endDate) {
        TenantInfo currentTenant = TenantContext.getCurrentTenant();
        Specification<Participant> spec = Specification.where(
                        ParticipantSpecifications.tenantMatches(currentTenant.getTenantId(), currentTenant.getTenantEntityId()))
                .and(ParticipantSpecifications.isNotDeleted())
                .and(ParticipantSpecifications.hasDateBetween(startDate, endDate));

        return participantRepositoryCustom.countByInterestStatus(spec);
    }


    private void updateParticipants(Participant participant, Map<String, Object> record) {
        participant.setName(getStringValue(record.get(ParticipantField.NAME.getHeaderName())));
        participant.setMobile(getStringValue(record.get(ParticipantField.MOBILE.getHeaderName())));
        participant.setLinkdlnUrl(getStringValue(record.get(ParticipantField.LINKEDIN_URL.getHeaderName())));
        participant.setCareerStage(getStringValue(record.get(ParticipantField.CAREER_STAGE.getHeaderName())));
        participant.setCollegeName(getStringValue(record.get(ParticipantField.COLLEGE_NAME.getHeaderName())));
        participant.setReferral(getStringValue(record.get(ParticipantField.REFERRAL.getHeaderName())));
        participant.setCity(getStringValue(record.get(ParticipantField.CITY.getHeaderName())));
        participant.setState(getStringValue(record.get(ParticipantField.STATE.getHeaderName())));
    }

    private void updateParticipantDetails(Participant participant, Map<ParticipantField, String> map) {
        participant.setName(map.get(ParticipantField.NAME));
        participant.setMobile(map.get(ParticipantField.MOBILE));
        participant.setLinkdlnUrl(map.get(ParticipantField.LINKEDIN_URL));
        participant.setCareerStage(map.get(ParticipantField.CAREER_STAGE));
        participant.setCollegeName(map.get(ParticipantField.COLLEGE_NAME));
        participant.setReferral(map.get(ParticipantField.REFERRAL));
        participant.setCity(map.get(ParticipantField.CITY));
        participant.setState(map.get(ParticipantField.STATE));
    }

    private String getStringValue(Object value) {
        return value != null ? value.toString() : "";
    }


    private String extractSheetId(String googleSheetUrl) {
        // Define the part of the URL before and after the sheet ID
        String prefix = "/d/";
        String suffix = "/edit";

        // Find the starting position of the sheet ID
        int startIndex = googleSheetUrl.indexOf(prefix) + prefix.length();
        int endIndex = googleSheetUrl.indexOf(suffix);

        // Extract and return the sheet ID
        if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
            return googleSheetUrl.substring(startIndex, endIndex);
        } else {
            throw new IllegalArgumentException("Invalid Google Sheet URL");
        }
    }

    private String handleCampaignIds(Long campaignId, String campaignAppered) {
        return campaignAppered + "," + campaignId;
    }

    // Helper method to check if  same campaignId exists in campaignAppeared
    private boolean checkCampaignIdExists(Long campaignId, String campaignAppeared) {
        // Convert campaignId to String for comparison
        String campaignIdStr = String.valueOf(campaignId);

        // Split the campaignAppeared string by commas
        String[] campaignIds = campaignAppeared.split(",");

        // Check if the campaignId is present in the array
        for (String id : campaignIds) {
            if (id.trim().equals(campaignIdStr)) {
                return true; // campaignId found
            }
        }
        return false; // campaignId not found
    }

    private PaginationResponse getPaginationResponse(Page<Participant> allParticipants) {
        PaginationResponse paginationResponse = new PaginationResponse();


        List<ParticipantDto> participantDtos = ParticipantMapper.INSTANCE.participantToParticipantDto(allParticipants.getContent());

        //setImageAndCampaignNameInParticipants(participantDtos);

        paginationResponse.setContent(participantDtos);
        paginationResponse.setTotalElements(allParticipants.getTotalElements());
        paginationResponse.setTotalPages(allParticipants.getTotalPages());
        paginationResponse.setPageSize(allParticipants.getSize());
        paginationResponse.setPageNumber(allParticipants.getNumber());
        paginationResponse.setFirstPage(allParticipants.isFirst());
        paginationResponse.setLastPage(allParticipants.isLast());
        return paginationResponse;
    }

}
