package com.techeazy.rms.model;

import com.techeazy.dms.entity.TechEazy;
import com.techeazy.rms.model.enumeration.InterestStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "rms_participant")
public class Participant extends TechEazy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long participantId;
    private String participantEmail;
    private String name;
    private String mobile;
    private String linkdlnUrl;
    private String careerStage; // experience level
    private String passingYear ;
    private String collegeName;
    private String city;
    private String state;
    private String referral;
    private String campaignAppeared;
    @Enumerated(EnumType.STRING)
    private InterestStatus interestStatus = InterestStatus.INITIAL_INTEREST;

    @PrePersist
    public  void setCreateDate(){
          this.setCreateDate(LocalDate.now());
    }
}
