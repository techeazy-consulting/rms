package com.techeazy.rms.repository;


import com.techeazy.rms.dto.InterestStatusCountDto;
import com.techeazy.rms.model.Participant;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public interface ParticipantRepositoryCustom {
    List<InterestStatusCountDto> countByInterestStatus(Specification<Participant> spec);
}
