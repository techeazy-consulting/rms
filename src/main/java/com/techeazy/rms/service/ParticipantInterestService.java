package com.techeazy.rms.service;


import com.techeazy.rms.model.Participant;

import java.util.Map;

public interface ParticipantInterestService {
    String handleParticipantInterest(String token);
    Map<String, String> generateInterestLinks(Participant participant, String campaignIds, String serverUrlWithEndpoint);
}
