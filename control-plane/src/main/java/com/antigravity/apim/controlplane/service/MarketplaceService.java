package com.antigravity.apim.controlplane.service;

import com.antigravity.apim.controlplane.entity.ApiDefinition;
import com.antigravity.apim.controlplane.entity.ClientApp;
import com.antigravity.apim.controlplane.entity.Subscription;
import com.antigravity.apim.controlplane.repository.ApiDefinitionRepository;
import com.antigravity.apim.controlplane.repository.ClientAppRepository;
import com.antigravity.apim.controlplane.repository.SubscriptionRepository;
import io.swagger.v3.oas.models.OpenAPI;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MarketplaceService {

    private final ApiDefinitionRepository apiDefinitionRepository;
    private final ClientAppRepository clientAppRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final OpenApiValidatorService openApiValidatorService;

    @Transactional
    public ApiDefinition publishApi(String name, String contextPath, String targetUrl, String openApiSpec) {
        // 1. Validate Spec
        OpenAPI openAPI = openApiValidatorService.validateAndParse(openApiSpec);

        // 2. Save
        ApiDefinition api = ApiDefinition.builder()
                .name(name)
                .version(openAPI.getInfo() != null ? openAPI.getInfo().getVersion() : "1.0.0")
                .contextPath(contextPath)
                .targetUrl(targetUrl)
                .openApiSpec(openApiSpec)
                .active(true)
                .build();

        return apiDefinitionRepository.save(api);
    }

    @Transactional
    public ClientApp registerClient(String name, String ownerId) {
        if (clientAppRepository.existsByNameAndOwnerId(name, ownerId)) {
            throw new IllegalArgumentException("Client App with this name already exists for this owner");
        }
        String clientId = UUID.randomUUID().toString();
        String clientSecret = UUID.randomUUID().toString().replace("-", ""); // simplified secret

        ClientApp app = ClientApp.builder()
                .clientId(clientId)
                .clientSecret(clientSecret)
                .name(name)
                .ownerId(ownerId)
                .active(true)
                .build();

        return clientAppRepository.save(app);
    }

    @Transactional
    public Subscription subscribe(String clientId, String apiId, String slaTier) {
        // Validate existence
        if (!clientAppRepository.existsById(clientId)) {
            throw new IllegalArgumentException("Invalid client ID");
        }
        if (!apiDefinitionRepository.existsById(apiId)) {
            throw new IllegalArgumentException("Invalid API ID");
        }
        if (subscriptionRepository.existsByClientIdAndApiId(clientId, apiId)) {
            throw new IllegalArgumentException("Subscription already exists for this Client and API");
        }

        Subscription sub = Subscription.builder()
                .clientId(clientId)
                .apiId(apiId)
                .slaTier(slaTier)
                .build();

        return subscriptionRepository.save(sub);
    }

    @Transactional(readOnly = true)
    public Iterable<ApiDefinition> getAllApis() {
        return apiDefinitionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Iterable<ClientApp> getAllClients() {
        return clientAppRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Iterable<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }
}
