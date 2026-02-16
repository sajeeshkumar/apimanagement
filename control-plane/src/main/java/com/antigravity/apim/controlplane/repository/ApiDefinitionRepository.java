package com.antigravity.apim.controlplane.repository;

import com.antigravity.apim.controlplane.entity.ApiDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApiDefinitionRepository extends JpaRepository<ApiDefinition, String> {
    List<ApiDefinition> findByActiveTrue();
}
