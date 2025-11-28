package com.techeazy.rms.dto;


import com.techeazy.rms.model.enumeration.InterestStatus;
import lombok.Data;

@Data
public class ParticipantDto {
    private Long participantId;
    private String participantEmail;
    private String name;
    private String mobile;
    private String linkdlnUrl;
    private String careerStage; // experience level
    private String passingYear ;
    private String collegeName;
    private String city;
    private String state;
    private String referral;
    private String campaignAppeared;
    private InterestStatus interestStatus;
}
