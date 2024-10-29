package com.techeazy.rmsservice.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TestService {
    @Scheduled(fixedRate = 5000)
    @ConditionalOnProperty(name = "scheduling.enabled", havingValue = "true")
    public void scheduledTask() {
        System.out.println("Scheduler is running...");
    }
}
