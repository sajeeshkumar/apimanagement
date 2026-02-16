package com.antigravity.apim.controlplane.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "api_definitions")
public class ApiDefinition {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;
    private String version;
    private String contextPath;
    private String targetUrl;

    @Lob
    private String openApiSpec;

    private boolean active;
}
