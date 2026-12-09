package com.careflow.opd.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class AuthenticationIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void apiRejectsAnonymousRequestsAndAcceptsConfiguredCredentials() {
        ResponseEntity<String> anonymous = restTemplate.getForEntity("/api/auth/session", String.class);
        ResponseEntity<String> invalidCredentials = restTemplate.withBasicAuth("demo", "wrong-password")
                .getForEntity("/api/auth/session", String.class);
        ResponseEntity<String> authenticated = restTemplate.withBasicAuth("demo", "demo")
                .getForEntity("/api/auth/session", String.class);
        ResponseEntity<String> unauthorizedReport = restTemplate.getForEntity("/api/reports/summary", String.class);
        ResponseEntity<String> authorizedReport = restTemplate.withBasicAuth("demo", "demo")
                .getForEntity("/api/reports/summary", String.class);

        assertEquals(401, anonymous.getStatusCode().value());
        assertEquals(401, invalidCredentials.getStatusCode().value());
        assertEquals(200, authenticated.getStatusCode().value());
        assertNotNull(authenticated.getBody());
        assertTrue(authenticated.getBody().contains("\"username\":\"demo\""));
        assertEquals(401, unauthorizedReport.getStatusCode().value());
        assertEquals(200, authorizedReport.getStatusCode().value());
        assertNotNull(authorizedReport.getBody());
        assertTrue(authorizedReport.getBody().contains("\"totalPatients\":0"));
    }
}
