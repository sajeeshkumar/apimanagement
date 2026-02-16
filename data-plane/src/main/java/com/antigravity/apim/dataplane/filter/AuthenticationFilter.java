package com.antigravity.apim.dataplane.filter;

import com.antigravity.apim.dataplane.service.ConfigSyncService;
import com.antigravity.apim.shared.dto.ClientAppDTO;
import com.antigravity.apim.shared.dto.SyncConfigDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private final ConfigSyncService configSyncService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info("AuthFilter intercepted request: {}", exchange.getRequest().getURI());
        String clientId = exchange.getRequest().getHeaders().getFirst("X-Client-Id");
        String clientSecret = exchange.getRequest().getHeaders().getFirst("X-Client-Secret");

        if (clientId == null || clientSecret == null) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        SyncConfigDTO config = configSyncService.getLatestConfig();
        if (config == null || config.getClients() == null) {
            // Secure by default: failure to load config means no access
            exchange.getResponse().setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
            return exchange.getResponse().setComplete();
        }

        Optional<ClientAppDTO> clientOpt = config.getClients().stream()
                .filter(c -> c.getClientId().equals(clientId))
                .findFirst();

        if (clientOpt.isEmpty() || !clientOpt.get().getClientSecret().equals(clientSecret)
                || !clientOpt.get().isActive()) {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }

        // Add client ID to attributes for downstream filters
        exchange.getAttributes().put("clientId", clientId);

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -100; // Run early
    }
}
