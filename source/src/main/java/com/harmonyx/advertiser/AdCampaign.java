package com.harmonyx.advertiser;

import com.harmonyx.catalog.Tag;
import com.harmonyx.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** PBI-18/19 Ad Campaign Submission & Genre Targeting (Rukshan's part). */
@Entity
@Table(name = "ad_campaign")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "advertiser_id", nullable = false)
    private User advertiser;

    private String name;

    @ManyToOne
    @JoinColumn(name = "target_genre_id")
    private Tag targetGenre;

    private java.math.BigDecimal budget;

    @Enumerated(EnumType.STRING)
    private CampaignStatus status;

    @Builder.Default
    private long impressions = 0L;

    @Builder.Default
    private long clicks = 0L;
}
