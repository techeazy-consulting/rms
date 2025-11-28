package com.techeazy.rms.controller;

import com.techeazy.dms.entity.PaginationResponse;
import com.techeazy.dms.entity.Response;
import com.techeazy.rms.model.Campaign;
import com.techeazy.rms.service.CampaignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/rms/api/campaigns")
@RequiredArgsConstructor
@Slf4j
public class RmsCampaignController {

    private final CampaignService campaignService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Response> createCampaignWithParams(
            @RequestParam("campaignName") String campaignName,
            @RequestParam("course") String course,
            @RequestParam(value = "googleSheetLink", required = false) String googleSheetLink,
            @RequestPart(value = "file", required = false) MultipartFile file) {

        log.info("createCampaignWithParams started at ::: {}", new Date());

        // build Campaign
        Campaign campaign = new Campaign(
                null,
                campaignName,
                course,
                googleSheetLink
        );

        Response response = campaignService.createCampaign(campaign, file);

        log.info("createCampaignWithParams ended at ::: {}", new Date());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Response> getAllCampaigns() {
        log.info("getAllCampaigns controller has started ::: {} ", new Date());
        Response response = campaignService.getAllCampaigns();
        log.info("getAllCampaigns controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Response> getAllPaginatedCampaign(
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "5", required = false) int pageSize
    ) {
        log.info("getAllPaginatedCampaign controller has started ::: {} ", new Date());
        PaginationResponse campaignsPaginated = campaignService.getCampaignsPaginated(pageNumber, pageSize);
        log.info("getAllPaginatedCampaign controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(
                new Response("LedgerHeads Fetched Successfully", campaignsPaginated), HttpStatus.OK
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<Response> getCampaignById(@PathVariable Long id) {
        log.info("getCampaignById controller has started ::: {} ", new Date());
        Response response = campaignService.getCampaignById(id);
        log.info("getCampaignById controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Response> updateCampaignById(
            @PathVariable Long id,
            @RequestParam("campaignName") String campaignName,
            @RequestParam("course") String course,
            @RequestParam(value = "googleSheetLink", required = false) String googleSheetLink,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        log.info("updateCampaignById controller has started ::: {} ", new Date());
        // build Campaign
        Campaign campaign = new Campaign(
                id,
                campaignName,
                course,
                googleSheetLink
        );
        Campaign updatedCampaign = campaignService.updateCampaign(campaign, file);
        log.info("updateCampaignById controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(new Response("Updated", updatedCampaign), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Response> deleteCampaignById(@PathVariable Long id) {
        log.info("deleteCampaignById controller has started ::: {} ", new Date());
        Response response = campaignService.deleteCampaignById(id);
        log.info("deleteCampaignById controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/names")
    public ResponseEntity<Response> getAllCampaignNames() {
        log.info("getAllCampaignNames controller has started ::: {} ", new Date());
        List<String> response = campaignService.getAllCampaignNames();
        log.info("getAllCampaignNames controller has ended ::: {} ", new Date());
        return new ResponseEntity<>(new Response("Campaign Names Fetched Successfully", response), HttpStatus.OK);
    }
}
