package com.harmonyx.catalog;

import com.harmonyx.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** PBI-05 Artist Profile & Verification Request (Muhadh's part). */
@Entity
@Table(name = "artist_profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArtistProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String stageName;

    @Lob
    private String bio;

    /** Link to an external portfolio/SoundCloud/YouTube etc., collected at the verification request. */
    private String portfolioLink;

    /** Preferred contact number, collected at the verification request. */
    private String contactNumber;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus;

    private String verificationNote;
}
