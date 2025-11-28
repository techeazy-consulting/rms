package com.techeazy.rms.repository;


import com.techeazy.rms.model.Campaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign,Long> {
    Optional<Campaign> findByCampaignName(String name);
    List<Campaign> findByDeleteDateIsNull();
    Page<Campaign> findByDeleteDateIsNull(Pageable pageable);
}
