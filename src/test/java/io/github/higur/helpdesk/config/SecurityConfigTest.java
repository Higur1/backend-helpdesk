package io.github.higur.helpdesk.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class SecurityConfigTest {

    @Test
    void corsOnlyAllowsConfiguredOrigins() {
        SecurityConfig securityConfig = new SecurityConfig(null, null, null);
        ReflectionTestUtils.setField(securityConfig, "allowedOrigins", List.of("http://localhost:4200"));

        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath("/customers");
        CorsConfiguration configuration = source.getCorsConfiguration(request);

        assertEquals(List.of("http://localhost:4200"), configuration.getAllowedOrigins());
        assertFalse(configuration.getAllowedOrigins().contains("*"));
        assertEquals(List.of("Authorization"), configuration.getExposedHeaders());
    }
}
