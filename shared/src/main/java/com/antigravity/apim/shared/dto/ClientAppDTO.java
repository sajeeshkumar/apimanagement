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
public class ClientAppDTO implements Serializable {
    private String clientId;
    private String clientSecret; // Only shown once or used for validation
    private String name;
    private String ownerId;
    private boolean active;
}
