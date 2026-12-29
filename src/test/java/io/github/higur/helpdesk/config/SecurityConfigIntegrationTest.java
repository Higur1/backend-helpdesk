package io.github.higur.helpdesk.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "EXPIRATION_TIME=3600000",
                "JWT_SECRET=test-secret-for-security-integration-tests"
        }
)
@ActiveProfiles("test")
public class SecurityConfigIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @LocalServerPort
    private int port;

    @Test
    void protectedEndpointWithoutTokenReturnsForbidden() {
        ResponseEntity<String> response = restTemplate.getForEntity("/customers", String.class);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void loginWithInvalidPasswordReturnsUnauthorized() {
        HttpResponse<String> response = login("higor@mail.com", "wrong-password");

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.statusCode());
        assertTrue(response.headers().firstValue(HttpHeaders.AUTHORIZATION).isEmpty());
    }

    @Test
    void adminLoginReturnsTokenThatAccessesProtectedEndpoint() {
        HttpResponse<String> loginResponse = login("higor@mail.com", "123");
        String authorization = loginResponse.headers()
                .firstValue(HttpHeaders.AUTHORIZATION).orElse(null);

        assertEquals(HttpStatus.OK.value(), loginResponse.statusCode());
        assertNotNull(authorization);
        assertTrue(authorization.startsWith("Bearer "));

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        ResponseEntity<String> response = restTemplate.exchange(
                "/customers",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("torvalds@mail.com"));
        assertNoSessionCookie(response.getHeaders());
    }

    @Test
    void customerTokenCannotAccessAdminAndTechnicianEndpoint() {
        HttpResponse<String> loginResponse = login("torvalds@mail.com", "abc");
        String authorization = loginResponse.headers()
                .firstValue(HttpHeaders.AUTHORIZATION).orElse(null);

        assertEquals(HttpStatus.OK.value(), loginResponse.statusCode());
        assertNotNull(authorization);

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        ResponseEntity<String> response = restTemplate.exchange(
                "/customers",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void h2ConsoleIsPublicInTestProfile() {
        ResponseEntity<String> response = restTemplate.getForEntity("/h2-console/", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("H2 Console"));
        assertNull(response.getHeaders().getFirst("X-Frame-Options"));
    }

    @Test
    void corsPreflightAllowsConfiguredOriginAndMethods() throws Exception {
        // TestRestTemplate drops Origin and Access-Control-Request-Method,
        // so the preflight goes through the JDK HttpClient instead.
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/customers"))
                .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertEquals("http://localhost:4200", response.headers()
                .firstValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN).orElse(null));
        String allowedMethods = response.headers()
                .firstValue(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS).orElse(null);
        assertNotNull(allowedMethods);
        assertTrue(allowedMethods.contains("GET"));
        assertTrue(allowedMethods.contains("POST"));
        assertTrue(allowedMethods.contains("PUT"));
        assertTrue(allowedMethods.contains("DELETE"));
    }

    @Test
    void passwordEncoderBeanUsesBCrypt() {
        String encoded = passwordEncoder.encode("123");

        assertTrue(passwordEncoder.matches("123", encoded));
    }

    private HttpResponse<String> login(String email, String password) {
        // TestRestTemplate cannot read a 401 response to a streamed POST body,
        // so login also goes through the JDK HttpClient.
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/login"))
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            return HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new IllegalStateException("Login request failed", e);
        }
    }

    private void assertNoSessionCookie(HttpHeaders headers) {
        List<String> cookies = headers.get(HttpHeaders.SET_COOKIE);
        if (cookies != null) {
            assertTrue(cookies.stream().noneMatch(cookie -> cookie.contains("JSESSIONID")));
        }
    }
}
