package com.antigravity.apim.dataplane.service;

import com.antigravity.apim.shared.dto.SyncConfigDTO;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class ConfigSyncService {

    @Value("${apim.control-plane.url}")
    private String controlPlaneUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Getter
    private volatile SyncConfigDTO latestConfig;

    @PostConstruct
    public void init() {
        fetchConfig();
    }

    public void fetchConfig() {
        try {
            log.info("Fetching config from Control Plane: {}", controlPlaneUrl);
            SyncConfigDTO config = restTemplate.getForObject(controlPlaneUrl + "/api/v1/sync", SyncConfigDTO.class);
            if (config != null) {
                this.latestConfig = config;
                log.info("Synced {} APIs and {} Clients", config.getApis().size(), config.getClients().size());
            }
        } catch (RestClientException e) {
            log.error("Failed to sync with Control Plane: {}", e.getMessage());
        }
    }
}
