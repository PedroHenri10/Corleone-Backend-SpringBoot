package com.corleone.config;

import com.corleone.security.JwtFilter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class SecurityConfigTest {

    private final SecurityConfig config = new SecurityConfig(
            mock(JwtFilter.class),
            new ObjectMapper(),
            "http://localhost:3000,http://localhost:5173");

    @Test
    void corsAceitaOrigensConfiguradasMetodosECredenciais() {
        var source = config.corsConfigurationSource();
        CorsConfiguration cors = source.getCorsConfiguration(new MockHttpServletRequest("GET", "/v1/api/clientes"));

        assertEquals(
                java.util.List.of("http://localhost:3000", "http://localhost:5173"),
                cors.getAllowedOriginPatterns());
        assertEquals(java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"), cors.getAllowedMethods());
        assertEquals(java.util.List.of("*"), cors.getAllowedHeaders());
        assertTrue(cors.getAllowCredentials());
    }

}
