package com.antigravity.apim.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiReleaseDTO implements Serializable {
    private String id;
    private String apiId;
    private String version;
    private String contextPath;
    private String targetUrl;
    private String swaggerContent; // The raw OpenAPI spec
    private boolean active;
}
