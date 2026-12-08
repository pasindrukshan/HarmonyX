package com.harmonyx.catalog;

import com.harmonyx.user.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistProfileRepository extends JpaRepository<ArtistProfile, Long> {
    Optional<ArtistProfile> findByUser(User user);

    List<ArtistProfile> findByVerificationStatus(VerificationStatus status);
}
