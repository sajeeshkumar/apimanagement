package com.antigravity.apim.controlplane.repository;

import com.antigravity.apim.controlplane.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {
    boolean existsByClientIdAndApiId(String clientId, String apiId);
}
