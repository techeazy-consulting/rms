package com.techeazy.rms.mapper;


import com.techeazy.rms.dto.CampaignDto;
import com.techeazy.rms.model.Campaign;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface CampaignMapper {
    CampaignMapper INSTANCE = Mappers.getMapper(CampaignMapper.class);
    CampaignDto campaignToCampaignDto(Campaign campaign);
    List<CampaignDto> campaignListToCampaignDtoList(List<Campaign> campaignList);
}
