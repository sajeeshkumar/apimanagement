package com.antigravity.apim.controlplane.controller;

import com.antigravity.apim.controlplane.entity.ApiDefinition;
import com.antigravity.apim.controlplane.entity.ClientApp;
import com.antigravity.apim.controlplane.entity.Subscription;
import com.antigravity.apim.controlplane.service.MarketplaceService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/marketplace")
@RequiredArgsConstructor
public class MarketplaceController {

    private final MarketplaceService marketplaceService;

    @PostMapping("/publish")
    public ResponseEntity<ApiDefinition> publish(@RequestBody PublishRequest req) {
        return ResponseEntity
                .ok(marketplaceService.publishApi(req.name, req.contextPath, req.targetUrl, req.openApiSpec));
    }

    @PostMapping("/register-client")
    public ResponseEntity<ClientApp> register(@RequestBody RegisterClientRequest req) {
        return ResponseEntity.ok(marketplaceService.registerClient(req.name, req.ownerId));
    }

    @PostMapping("/subscribe")
    public ResponseEntity<Subscription> subscribe(@RequestBody SubscribeRequest req) {
        return ResponseEntity.ok(marketplaceService.subscribe(req.clientId, req.apiId, req.slaTier));
    }

    @GetMapping("/apis")
    public ResponseEntity<Iterable<ApiDefinition>> getAllApis() {
        return ResponseEntity.ok(marketplaceService.getAllApis());
    }

    @GetMapping("/clients")
    public ResponseEntity<Iterable<ClientApp>> getAllClients() {
        return ResponseEntity.ok(marketplaceService.getAllClients());
    }

    @GetMapping("/subscriptions")
    public ResponseEntity<Iterable<Subscription>> getAllSubscriptions() {
        return ResponseEntity.ok(marketplaceService.getAllSubscriptions());
    }

    @Data
    public static class PublishRequest {
        String name;
        String contextPath;
        String targetUrl;
        String openApiSpec;
    }

    @Data
    public static class RegisterClientRequest {
        String name;
        String ownerId;
    }

    @Data
    public static class SubscribeRequest {
        String clientId;
        String apiId;
        String slaTier;
    }
}
