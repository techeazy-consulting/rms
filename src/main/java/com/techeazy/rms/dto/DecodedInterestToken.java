package com.techeazy.rms.dto;


import com.techeazy.rms.model.enumeration.InterestStatus;

public record DecodedInterestToken(Long participantId, String campaignIds, InterestStatus status) {}

