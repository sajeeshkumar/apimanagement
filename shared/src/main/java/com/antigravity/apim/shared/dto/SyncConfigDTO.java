package com.antigravity.apim.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncConfigDTO implements Serializable {
    private List<ApiReleaseDTO> apis;
    private List<ClientAppDTO> clients;
    private List<SubscriptionDTO> subscriptions;
    private long timestamp;
}
