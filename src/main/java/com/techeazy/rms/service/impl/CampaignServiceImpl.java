package com.techeazy.rms.service.impl;

import com.techeazy.dms.config.tenant.TenantContext;
import com.techeazy.dms.config.tenant.TenantInfo;
import com.techeazy.dms.entity.PaginationResponse;
import com.techeazy.dms.entity.Response;
import com.techeazy.dms.exception.BadRequestException;
import com.techeazy.rms.dto.CampaignDto;
import com.techeazy.rms.mapper.CampaignMapper;
import com.techeazy.rms.mapper.PaginationMapper;
import com.techeazy.rms.model.Campaign;
import com.techeazy.rms.repository.CampaignRepository;
import com.techeazy.rms.service.CampaignService;
import com.techeazy.rms.service.ParticipantService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampaignServiceImpl implements CampaignService {

    private final CampaignRepository campaignRepository;
    private final ParticipantService participantService;


    @Override
    @Transactional
    public Response createCampaign(Campaign campaign, MultipartFile file) {
        log.info("createCampaign service  has started ::: {} ", new Date());
        Campaign savedCampaign;
        try {
            savedCampaign = campaignRepository.save(campaign);
            if (campaign.getGoogleSheetLink() != null) {
                TenantInfo currentTenant = TenantContext.getCurrentTenant();

                participantService.saveParticipantInDBService(currentTenant);
            } else if (file != null) {
                participantService.createParticipantByCsv(savedCampaign, file);
            }
        } catch (Exception e) {
            log.error("Error in createCampaign service  ::: ", e);
            throw new RuntimeException(e.getMessage());
        }
        log.info("createCampaign service  has ended ::: {} ", new Date());
        return new Response("Campaign created successfully", savedCampaign);
    }

    @Override
    public Response getAllCampaigns() {
        log.info("getCampaigns service  has started ::: {} ", new Date());
        List<Campaign> allCampaigns;
        try {
            allCampaigns = campaignRepository.findAll();
        } catch (Exception e) {
            log.info("Error in getCampaigns service  ::: {} ", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
        log.info("getCampaigns service  has ended ::: {} ", new Date());
        return new Response("All Campaigns fetched successfully", allCampaigns);
    }

    @Override
    public PaginationResponse getCampaignsPaginated(int pageNumber, int pageSize) {
        log.info("getCampaignsPaginated service has started ::: {}", new Date());
        try {
            Pageable pageable = PageRequest.of(pageNumber, pageSize);
            Page<Campaign> paginatedCampaigns = campaignRepository.findByDeleteDateIsNull(pageable);
            List<CampaignDto> campaignDtos = CampaignMapper.INSTANCE.campaignListToCampaignDtoList(paginatedCampaigns.getContent());
            PaginationResponse paginationResponse = PaginationMapper.getPaginationResponse(paginatedCampaigns, campaignDtos);
            log.info("getCampaignsPaginated service has ended ::: {}", new Date());
            return paginationResponse;
        } catch (Exception e) {
            log.error("Error in getCampaignsPaginated service ::: {}", new Date());
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    @Transactional
    public Response getCampaignById(Long campaignId) {
        log.info("getCampaignById service  has started ::: {} ", new Date());
        Response response;
        try {
            Optional<Campaign> campaign = campaignRepository.findById(campaignId);
            if (campaign.isPresent()) {
                response = new Response("Campaign fetched successfully", campaign.get());
            } else {
                response = new Response("Campaign for id " + campaignId + "not found", null);
            }
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("campaignId cannot be null");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        log.info("getCampaignById service  has ended ::: {} ", new Date());
        return response;
    }

    @Override
    public Response deleteCampaignById(Long campaignId) {
        log.info("deleteCampaignById service  has started ::: {} ", new Date());
        Response response;
        try {
            Optional<Campaign> optionalCampaign = campaignRepository.findById(campaignId);

            if (optionalCampaign.isEmpty()) {
                throw new BadRequestException("Campaign for id " + campaignId + " not found");
            }
            Campaign campaign = optionalCampaign.get();
            campaign.setDeleteDate(LocalDate.now());
            campaignRepository.save(campaign);
            response = new Response("Campaign deleted successfully", null);
        } catch (BadRequestException e) {
            throw new BadRequestException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("campaignId cannot be null");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        log.info("deleteCampaignById service  has ended ::: {} ", new Date());
        return response;
    }

    @Override
    public List<String> getAllCampaignNames() {
        log.info("getAllCampaignNames service  has started ::: {} ", new Date());
        List<String> allCampaignNames;
        try {
            allCampaignNames = campaignRepository.findAll().stream().map(Campaign::getCampaignName).collect(Collectors.toList());
        } catch (Exception e) {
            log.info("Error in getCampaignNames service  ::: {} ", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
        log.info("getAllCampaignNames service  has ended ::: {} ", new Date());
        return allCampaignNames;
    }

    @Override
    public Campaign updateCampaign(Campaign campaign, MultipartFile file) {
        Optional<Campaign> existingCampaign = campaignRepository.findById(campaign.getId());
        if (existingCampaign.isPresent()) {
            Campaign updatedCampaign = existingCampaign.get();
            updatedCampaign.setCampaignName(campaign.getCampaignName());
            updatedCampaign.setCourse(campaign.getCourse());
            if (campaign.getGoogleSheetLink() != null) {
                updatedCampaign.setGoogleSheetLink(campaign.getGoogleSheetLink());
            }
            Campaign savedCampaign = campaignRepository.save(updatedCampaign);
            if (file != null) {
                participantService.createParticipantByCsv(updatedCampaign, file);
                return updatedCampaign;
            }
            return savedCampaign;
        } else {
            throw new BadRequestException("Campaign with id " + campaign.getId() + " not found");
        }
    }

    @Override
    public List<Campaign> getAllCampaign() {
        return campaignRepository.findByDeleteDateIsNull();
    }
}
