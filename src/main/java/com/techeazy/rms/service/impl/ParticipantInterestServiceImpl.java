package com.techeazy.rms.service.impl;

import com.techeazy.rms.dto.DecodedInterestToken;
import com.techeazy.rms.dto.StudentAssessmentTrackerDto;
import com.techeazy.rms.model.Campaign;
import com.techeazy.rms.model.Participant;
import com.techeazy.rms.model.enumeration.AssessmentTrackerEntity;
import com.techeazy.rms.model.enumeration.InterestStatus;
import com.techeazy.rms.model.enumeration.StudentAssessmentStatus;
import com.techeazy.rms.repository.ParticipantRepository;
import com.techeazy.rms.service.CampaignService;
import com.techeazy.rms.service.ParticipantInterestService;
import com.techeazy.rms.service.StudentAssessmentTrackerService;
import com.techeazy.rms.util.ParticipantInterestTokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParticipantInterestServiceImpl implements ParticipantInterestService {

    private final ParticipantRepository participantRepository;
    private final StudentAssessmentTrackerService studentAssessmentTrackerService;
    private final CampaignService campaignService;
    private final ParticipantInterestTokenUtil participantInterestTokenUtil;

    public String handleParticipantInterest(String token) {
        try {
            DecodedInterestToken data = participantInterestTokenUtil.decodeToken(token);

            Participant participant = participantRepository.findByParticipantId(data.participantId())
                    .orElseThrow(() -> new RuntimeException("Invalid participant"));

            participant.setInterestStatus(data.status());
            participantRepository.save(participant);


            String campaignNamesByIds = this.getCampaignNamesByIds(data.campaignIds());

            // create StudentAssessmentTracker as well
            StudentAssessmentTrackerDto studentAssessmentTracker = new StudentAssessmentTrackerDto(
                    campaignNamesByIds,
                    participant.getParticipantId(),
                    data.campaignIds(),
                    null,
                    StudentAssessmentStatus.valueOf(data.status().name()),
                    AssessmentTrackerEntity.PARTICIPANT
            );
            studentAssessmentTrackerService.create(studentAssessmentTracker);

            log.info("Participant interest updated for getParticipantId  {} ::: {}", participant.getParticipantId(), data.status());
            return data.status().name().toLowerCase();
        } catch (Exception e) {
            log.error("Error handling participant interest for token {}: {}", token, e.getMessage());
            throw new RuntimeException("Invalid token or participant not found", e);
        }
    }


    public Map<String, String> generateInterestLinks(Participant participant, String campaignIds, String serverUrlWithEndpoint) {
        Map<String, String> links = new HashMap<>();

        for (InterestStatus status : List.of(
                InterestStatus.INTERESTED,
                InterestStatus.NOT_INTERESTED,
                InterestStatus.UNSUBSCRIBED
        )) {
            String token = participantInterestTokenUtil.generateToken(participant.getParticipantId(), campaignIds, status);
            String fullUrl = serverUrlWithEndpoint.replace("{token}", token);
            links.put(status.name().toLowerCase(), fullUrl);
        }

        return links;
    }

    public String getCampaignNamesByIds(String campaignIdsString) {
        List<String> campaignIds = List.of(campaignIdsString.split(","));
        List<Campaign> campaigns = campaignService.getAllCampaign().stream()
                .filter(campaign -> campaignIds.contains(String.valueOf(campaign.getId())))
                .toList();

        if (campaigns.isEmpty()) {
            throw new RuntimeException("No campaigns found for the provided IDs: " + campaignIdsString);
        }

        return campaigns.stream()
                .map(Campaign::getCampaignName)
                .collect(Collectors.joining(", "));
    }
}

/*
{
  "interested": "https://yourdomain.com/api/interest/click?token=eyJhbGciOi...",
  "not_interested": "https://yourdomain.com/api/interest/click?token=eyJhbGciOi...",
  "unsubscribed": "https://yourdomain.com/api/interest/click?token=eyJhbGciOi..."
}
* */