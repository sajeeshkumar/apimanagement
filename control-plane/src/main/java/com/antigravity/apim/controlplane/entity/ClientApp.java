package com.antigravity.apim.controlplane.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "client_apps")
public class ClientApp {
    @Id
    private String clientId;

    private String clientSecret;
    private String name;
    private String ownerId; // rudimentary user mapping

    private boolean active;
}
