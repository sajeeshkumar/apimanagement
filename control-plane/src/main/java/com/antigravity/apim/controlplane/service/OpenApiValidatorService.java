package com.antigravity.apim.controlplane.service;

import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import org.springframework.stereotype.Service;

@Service
public class OpenApiValidatorService {

    public OpenAPI validateAndParse(String swaggerContent) {
        SwaggerParseResult result = new OpenAPIV3Parser().readContents(swaggerContent);
        if (result.getMessages() != null && !result.getMessages().isEmpty()) {
            // Simplified validation check
            if (result.getOpenAPI() == null) {
                throw new IllegalArgumentException("Invalid OpenAPI Spec: " + String.join(", ", result.getMessages()));
            }
        }
        return result.getOpenAPI();
    }
}
