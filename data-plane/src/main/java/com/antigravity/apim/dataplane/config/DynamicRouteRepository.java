package com.antigravity.apim.dataplane.config;

import com.antigravity.apim.dataplane.service.ConfigSyncService;
import com.antigravity.apim.shared.dto.ApiReleaseDTO;
import com.antigravity.apim.shared.dto.SyncConfigDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.cloud.gateway.handler.predicate.PredicateDefinition;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class DynamicRouteRepository implements RouteDefinitionRepository {

    private final ConfigSyncService configSyncService;
    private final ApplicationEventPublisher publisher;

    @Override
    public Flux<RouteDefinition> getRouteDefinitions() {
        SyncConfigDTO config = configSyncService.getLatestConfig();
        if (config == null || config.getApis() == null) {
            log.warn("No config found or APIs empty");
            return Flux.empty();
        }
        log.info("Found {} APIs in config", config.getApis().size());

        List<RouteDefinition> routes = new ArrayList<>();
        for (ApiReleaseDTO api : config.getApis()) {
            if (!api.isActive())
                continue;

            RouteDefinition route = new RouteDefinition();
            route.setId(api.getId());

            // Target URI
            route.setUri(URI.create(api.getTargetUrl()));

            // Predicate: Path=/contextPath/**
            PredicateDefinition predicate = new PredicateDefinition();
            predicate.setName("Path");
            predicate.addArg("0", api.getContextPath() + "/**");
            route.getPredicates().add(predicate);

            // Filter: StripPrefix=1 to remove context path
            org.springframework.cloud.gateway.filter.FilterDefinition stripPrefix = new org.springframework.cloud.gateway.filter.FilterDefinition(
                    "StripPrefix=1");
            route.getFilters().add(stripPrefix);

            routes.add(route);
        }
        return Flux.fromIterable(routes);
    }

    @Override
    public Mono<Void> save(Mono<RouteDefinition> route) {
        return Mono.empty(); // Read-only
    }

    @Override
    public Mono<Void> delete(Mono<String> routeId) {
        return Mono.empty(); // Read-only
    }

    @Scheduled(fixedDelayString = "${apim.control-plane.sync-interval-ms}")
    public void refreshRoutes() {
        configSyncService.fetchConfig();
        publisher.publishEvent(new RefreshRoutesEvent(this));
    }
}
