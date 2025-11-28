package com.techeazy.rms.repository;

import com.techeazy.rms.dto.InterestStatusCountDto;
import com.techeazy.rms.model.Participant;
import com.techeazy.rms.model.enumeration.InterestStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ParticipantRepositoryCustomImpl implements ParticipantRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<InterestStatusCountDto> countByInterestStatus(Specification<Participant> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<Participant> root = query.from(Participant.class);

        // SELECT interestStatus, COUNT(participantId)
        query.multiselect(
                root.get("interestStatus").alias("interestStatus"),
                cb.count(root.get("participantId")).alias("count")
        );

        // Apply specification predicate
        if (spec != null) {
            Predicate predicate = spec.toPredicate(root, query, cb);
            if (predicate != null) {
                query.where(predicate);
            }
        }

        // GROUP BY interestStatus
        query.groupBy(root.get("interestStatus"));

        List<Tuple> result = entityManager.createQuery(query).getResultList();

        // Map to DTO
        return result.stream()
                .map(tuple -> new InterestStatusCountDto(
                        tuple.get("interestStatus", InterestStatus.class),
                        tuple.get("count", Long.class)
                ))
                .collect(Collectors.toList());
    }

}
