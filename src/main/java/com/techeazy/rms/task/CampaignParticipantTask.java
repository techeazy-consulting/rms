package com.techeazy.rms.task;

import com.techeazy.rms.service.ParticipantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CampaignParticipantTask {
    private final ParticipantService participantService;

    //@Scheduled(fixedRate = 1800000)
    public void dailyCampaignRefresh(){
        // Need to iterate all available tenant and need to pass in it
        //participantService.saveParticipantInDBService(TenantInfo currentTenant);
    }
}
/*
 @Async runs the method in a new thread (from a thread pool).
Spring AOP-based context (like tenant info, request attributes, security context, etc.) are not automatically passed to the new thread.
* */