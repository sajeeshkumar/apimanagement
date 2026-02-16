package com.antigravity.apim.dataplane.filter;

import com.antigravity.apim.dataplane.service.ConfigSyncService;
import com.antigravity.apim.shared.dto.SubscriptionDTO;
import com.antigravity.apim.shared.dto.SyncConfigDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
@RequiredArgsConstructor
public class SlaRateLimitFilter implements GlobalFilter, Ordered {

    private final ConfigSyncService configSyncService;

    // Simple in-memory storage: ClientID -> {WindowStartTimestamp -> Count}
    // In production, use Redis.
    private final Map<String, WindowCounter> requestCounts = new ConcurrentHashMap<>();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String clientId = exchange.getAttribute("clientId");
        if (clientId == null) {
            // Auth filter should have caught this, but just in case
            return chain.filter(exchange);
        }

        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        String apiId = route != null ? route.getId() : null;

        if (apiId == null)
            return chain.filter(exchange);

        SyncConfigDTO config = configSyncService.getLatestConfig();
        if (config == null)
            return chain.filter(exchange);

        // Find Subscription
        SubscriptionDTO sub = config.getSubscriptions().stream()
                .filter(s -> s.getClientId().equals(clientId) && s.getApiId().equals(apiId))
                .findFirst()
                .orElse(null);

        if (sub == null) {
            // No subscription for this API?
            // Strict mode: Forbidden. Loose mode: allow default limits. Strict for now.
            log.warn("No subscription found for client {} on API {}", clientId, apiId);
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }

        int limit = sub.getSlaPolicy().getRequestLimit();
        int window = sub.getSlaPolicy().getTimeWindowSeconds();

        if (isRateLimited(clientId + ":" + apiId, limit, window)) {
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", "0");
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange);
    }

    private boolean isRateLimited(String key, int limit, int windowSeconds) {
        WindowCounter counter = requestCounts.computeIfAbsent(key,
                k -> new WindowCounter(Instant.now().getEpochSecond()));
        long currentWindow = Instant.now().getEpochSecond() / windowSeconds;

        synchronized (counter) {
            long windowStart = counter.windowStartTimestamp / windowSeconds;
            if (currentWindow > windowStart) {
                // New window, reset
                counter.windowStartTimestamp = Instant.now().getEpochSecond();
                counter.count.set(0);
            }

            if (counter.count.incrementAndGet() > limit) {
                return true;
            }
        }
        return false;
    }

    private static class WindowCounter {
        long windowStartTimestamp;
        AtomicInteger count = new AtomicInteger(0);

        WindowCounter(long start) {
            this.windowStartTimestamp = start;
        }
    }

    @Override
    public int getOrder() {
        return -1; // Run after Auth (-100)
    }
}
