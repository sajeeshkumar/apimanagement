package com.antigravity.apim.controlplane.service;

import com.antigravity.apim.controlplane.entity.ApiDefinition;
import com.antigravity.apim.controlplane.entity.ClientApp;
import com.antigravity.apim.controlplane.entity.Subscription;
import com.antigravity.apim.controlplane.repository.ApiDefinitionRepository;
import com.antigravity.apim.controlplane.repository.ClientAppRepository;
import com.antigravity.apim.controlplane.repository.SubscriptionRepository;
import com.antigravity.apim.shared.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SyncService {

    private final ApiDefinitionRepository apiDefinitionRepository;
    private final ClientAppRepository clientAppRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional(readOnly = true)
    public SyncConfigDTO getSyncConfig() {
        List<ApiDefinition> activeApis = apiDefinitionRepository.findByActiveTrue();
        List<ClientApp> activeClients = clientAppRepository.findByActiveTrue();
        // Assuming all subscriptions for active clients/APIs are valid for now
        List<Subscription> subscriptions = subscriptionRepository.findAll();

        List<ApiReleaseDTO> apiDtos = activeApis.stream().map(this::mapToDto).collect(Collectors.toList());
        List<ClientAppDTO> clientDtos = activeClients.stream().map(this::mapToDto).collect(Collectors.toList());
        List<SubscriptionDTO> subDtos = subscriptions.stream().map(this::mapToDto).collect(Collectors.toList());

        return SyncConfigDTO.builder()
                .apis(apiDtos)
                .clients(clientDtos)
                .subscriptions(subDtos)
                .timestamp(Instant.now().toEpochMilli())
                .build();
    }

    private ApiReleaseDTO mapToDto(ApiDefinition api) {
        return ApiReleaseDTO.builder()
                .id(api.getId())
                .apiId(api.getId())
                .version(api.getVersion())
                .contextPath(api.getContextPath())
                .targetUrl(api.getTargetUrl())
                // .swaggerContent(api.getOpenApiSpec()) // Could optimize to send only if
                // needed
                .active(api.isActive())
                .build();
    }

    private ClientAppDTO mapToDto(ClientApp app) {
        return ClientAppDTO.builder()
                .clientId(app.getClientId())
                .clientSecret(app.getClientSecret()) // CAUTION: Sent to Data Plane securely (internal network)
                .name(app.getName())
                .ownerId(app.getOwnerId())
                .active(app.isActive())
                .build();
    }

    private SubscriptionDTO mapToDto(Subscription sub) {
        return SubscriptionDTO.builder()
                .id(sub.getId())
                .apiId(sub.getApiId())
                .clientId(sub.getClientId())
                .slaPolicy(resolveSla(sub.getSlaTier()))
                .build();
    }

    private SlaPolicyDTO resolveSla(String tier) {
        // Mock resolution. In real world, fetch from DB
        int limit = 10;
        if ("GOLD".equalsIgnoreCase(tier)) {
            limit = 100;
        } else if ("FREE".equalsIgnoreCase(tier)) {
            limit = 5;
        }
        return SlaPolicyDTO.builder()
                .name(tier)
                .requestLimit(limit)
                .timeWindowSeconds(60) // Per minute
                .build();
    }
}
