package com.techeazy.rms.model;

import com.techeazy.dms.entity.TechEazy;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor 
@Table(name = "rms_campaign")
public class Campaign extends TechEazy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String campaignName;
    private String course;
    private String googleSheetLink;


    public Campaign(Long id, String campaignName, String course, String googleSheetLink) {
        this.id = id;
        this.campaignName = campaignName;
        this.course = course;
        this.googleSheetLink = googleSheetLink;
    }


    @PrePersist
    public void prePersist() {
        this.setCreateDate(LocalDate.now());
    }
}
