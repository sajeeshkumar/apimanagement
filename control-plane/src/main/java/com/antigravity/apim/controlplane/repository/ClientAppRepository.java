package com.antigravity.apim.controlplane.repository;

import com.antigravity.apim.controlplane.entity.ClientApp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClientAppRepository extends JpaRepository<ClientApp, String> {
    List<ClientApp> findByActiveTrue();

    boolean existsByNameAndOwnerId(String name, String ownerId);
}
