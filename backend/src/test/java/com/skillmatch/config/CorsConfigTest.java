package com.skillmatch.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

@SpringBootTest
@ActiveProfiles("test")
class CorsConfigTest {

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Test
    void allowsLocalFrontendOrigins() {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/auth/login");
        CorsConfiguration configuration = corsConfigurationSource.getCorsConfiguration(request);
        assertNotNull(configuration);

        assertEquals("http://localhost:5173",
                configuration.checkOrigin("http://localhost:5173"));
        assertEquals("http://127.0.0.1:5173",
                configuration.checkOrigin("http://127.0.0.1:5173"));
    }
}
