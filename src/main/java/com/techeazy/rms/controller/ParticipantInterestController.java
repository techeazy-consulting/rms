package com.techeazy.rms.controller;

import com.techeazy.rms.service.ParticipantInterestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/gateway/participant-interest")
@RequiredArgsConstructor
public class ParticipantInterestController {
    private final ParticipantInterestService participantInterestService;

    @Value("${gateway.frontend-url}")
    private String frontendUrl;

    @Value("${rms.participant-redirect.interest-endpoint}")
    private String participantInterestEndpoint;

    @GetMapping("/click")
    public ResponseEntity<String> handleClick(@RequestParam("token") String token) {

        String frontendUrlWithEndpoint = frontendUrl + participantInterestEndpoint;

        try {
            String updatedStatus = participantInterestService.handleParticipantInterest(token);

            String frontendUrlWithStatus = frontendUrlWithEndpoint.replace("{status}", updatedStatus);

            // Redirect to frontend thank-you page with status info
            URI redirectUri = URI.create(frontendUrlWithStatus);
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(redirectUri);
            return new ResponseEntity<>(headers, HttpStatus.FOUND); // 302 Redirect

        } catch (Exception e) {
            // Redirect to frontend error page
            String frontendUrlWithStatus = frontendUrlWithEndpoint.replace("{status}", "error");
            URI errorUri = URI.create(frontendUrlWithStatus);
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(errorUri);

            return new ResponseEntity<>(headers, HttpStatus.FOUND);
        }
    }
}
