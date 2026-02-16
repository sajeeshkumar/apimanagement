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
public class SlaPolicyDTO implements Serializable {
    private String id;
    private String name;
    private int requestLimit;
    private int timeWindowSeconds; // e.g., 60 for per minute
}
