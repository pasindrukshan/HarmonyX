package com.harmonyx.advertiser;

import com.harmonyx.user.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdCampaignRepository extends JpaRepository<AdCampaign, Long> {
    List<AdCampaign> findByAdvertiser(User advertiser);
}
