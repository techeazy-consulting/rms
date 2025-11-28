package com.techeazy.rms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignDto {
    private Long id;
    private String campaignName;
    private String course;
    private String googleSheetLink;
}
