package com.techeazy.rms.service;


import com.techeazy.dms.entity.PaginationResponse;
import com.techeazy.dms.entity.Response;
import com.techeazy.rms.model.Campaign;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CampaignService {
     Response createCampaign(Campaign campaign, MultipartFile file);

     Response getAllCampaigns();

     PaginationResponse getCampaignsPaginated(int pageNumber, int pageSize);

     Response getCampaignById(Long campaignId);

     Response deleteCampaignById(Long campaignId);

     Campaign updateCampaign(Campaign campaign, MultipartFile file);

     List<String> getAllCampaignNames();

     List<Campaign> getAllCampaign();
}

