package com.techeazy.rms.dto;

import com.techeazy.rms.model.enumeration.InterestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class InterestStatusCountDto {
    private InterestStatus interestStatus;
    private Long count;
}
