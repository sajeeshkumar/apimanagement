package com.antigravity.apim.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionDTO implements Serializable {
    private String id;
    private String clientId;
    private String apiId;
    private SlaPolicyDTO slaPolicy;
}
