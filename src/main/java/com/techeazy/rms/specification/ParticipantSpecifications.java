package com.techeazy.rms.specification;



import com.techeazy.rms.model.Participant;
import com.techeazy.rms.model.enumeration.InterestStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
public class ParticipantSpecifications {
    // Specification for filtering by careerStages
    public static Specification<Participant> hasCareerStages(List<String> careerStages) {
        return (root, query, criteriaBuilder) ->
                careerStages == null || careerStages.isEmpty()
                        ? null
                        : root.get("careerStage").in(careerStages);
    }

    // Specification for filtering by passingYears
    public static Specification<Participant> hasPassingYears(List<String> passingYears) {
        return (root, query, criteriaBuilder) ->
                passingYears == null || passingYears.isEmpty()
                        ? null
                        : root.get("passingYear").in(passingYears);
    }


    // Specification for filtering participants by campaignId in campaignAppeared
    public static Specification<Participant> hasCampaignId(String campaignId) {
        return (root, query, criteriaBuilder) -> {
            if (campaignId == null || campaignId.isEmpty()) {
                return null; // No filter if campaignId is null or empty
            }

            // Build the `LIKE` conditions
            String likePattern1 = "%," + campaignId + ",%";
            String likePattern2 = campaignId + ",%";
            String likePattern3 = "%," + campaignId;
            String likePattern4 = campaignId;

            return criteriaBuilder.or(
                    criteriaBuilder.like(root.get("campaignAppeared"), likePattern1),
                    criteriaBuilder.like(root.get("campaignAppeared"), likePattern2),
                    criteriaBuilder.like(root.get("campaignAppeared"), likePattern3),
                    criteriaBuilder.equal(root.get("campaignAppeared"), likePattern4)
            );
        };
    }

    // Specification for filtering participants by multiple campaignIds in campaignAppeared
    public static Specification<Participant> hasAnyCampaignId(List<String> campaignIds) {
        return (root, query, criteriaBuilder) -> {
            if (campaignIds == null || campaignIds.isEmpty()) {
                return null; // No filter if list is empty
            }

            // Build predicates for each campaignId
            return criteriaBuilder.or(
                    campaignIds.stream()
                            .map(campaignId -> {
                                String likePattern1 = "%," + campaignId + ",%";
                                String likePattern2 = campaignId + ",%";
                                String likePattern3 = "%," + campaignId;
                                String likePattern4 = campaignId;

                                return criteriaBuilder.or(
                                        criteriaBuilder.like(root.get("campaignAppeared"), likePattern1),
                                        criteriaBuilder.like(root.get("campaignAppeared"), likePattern2),
                                        criteriaBuilder.like(root.get("campaignAppeared"), likePattern3),
                                        criteriaBuilder.equal(root.get("campaignAppeared"), likePattern4)
                                );
                            })
                            .toArray(Predicate[]::new)
            );
        };
    }

    public static Specification<Participant> isNotDeleted() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isNull(root.get("deleteDate"));
    }

    // Specification for status not being OPENED or CLICKS
    public static Specification<Participant> interestStatusIn(List<InterestStatus> includeStatus) {
        return (root, query, criteriaBuilder) ->
                root.get("interestStatus").in(includeStatus);
    }

    public static Specification<Participant> hasDateBetween(LocalDate startDate, LocalDate endDate) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            if (startDate != null && endDate != null) {
                predicate = criteriaBuilder.between(root.get("createDate"), startDate, endDate);
            } else if (startDate != null) {
                predicate = criteriaBuilder.greaterThanOrEqualTo(root.get("createDate"), startDate);
            } else if (endDate != null) {
                predicate = criteriaBuilder.lessThanOrEqualTo(root.get("createDate"), endDate);
            }

            return predicate;
        };
    }

    // tenant matches
    public static Specification<Participant> tenantMatches(String tenantId, String tenantEntityId) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.and(
                criteriaBuilder.equal(root.get("tenantId"), tenantId),
                criteriaBuilder.equal(root.get("tenantEntityId"), tenantEntityId)
        );
    }

}
