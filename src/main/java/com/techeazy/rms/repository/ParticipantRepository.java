package com.techeazy.rms.repository;


import com.techeazy.rms.model.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant,String>, JpaSpecificationExecutor<Participant> {
    List<Participant> findByParticipantEmailIn(List<String> participantEmailList);

    Optional<Participant> findByParticipantId(Long participantId);
}
