package com.corleone.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenApiConfigTest {

    private final OpenAPI openAPI = new OpenApiConfig().customOpenApi();

    @Test
    void documentacaoTemInformacoesDaApi() {
        assertEquals("Corleone API", openAPI.getInfo().getTitle());
        assertEquals("1.0.0", openAPI.getInfo().getVersion());
        assertEquals("MIT", openAPI.getInfo().getLicense().getName());
        assertEquals("Pedro Henrique", openAPI.getInfo().getContact().getName());
    }

    @Test
    void documentacaoDeclaraBearerJwtComoSeguranca() {
        assertNotNull(openAPI.getComponents().getSecuritySchemes().get("bearerAuth"));
        var scheme = openAPI.getComponents().getSecuritySchemes().get("bearerAuth");

        assertEquals("bearerAuth", scheme.getName());
        assertEquals("bearer", scheme.getScheme());
        assertEquals("JWT", scheme.getBearerFormat());
        assertEquals(SecurityScheme.Type.HTTP, scheme.getType());
        assertTrue(openAPI.getSecurity().getFirst().containsKey("bearerAuth"));
    }
}
