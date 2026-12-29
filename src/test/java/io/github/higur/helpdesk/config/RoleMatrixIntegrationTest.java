package io.github.higur.helpdesk.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "EXPIRATION_TIME=3600000",
                "JWT_SECRET=test-secret-for-role-matrix"
        }
)
@ActiveProfiles("test")
public class RoleMatrixIntegrationTest {

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void technicianCannotManageCustomers() throws Exception {
        String token = login("linus@mail.com", "234");

        assertEquals(HttpStatus.FORBIDDEN.value(), send("POST", "/customers", token,
                "{\"name\":\"New\",\"cpf\":\"606.884.650-48\",\"email\":\"new@mail.com\",\"password\":\"12345678\",\"department\":\"Finance\",\"phone\":\"11999998888\",\"workplace\":\"Building A\"}").statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), send("PUT", "/customers/13", token,
                "{\"name\":\"Changed\",\"department\":\"Finance\",\"phone\":\"11999998888\",\"workplace\":\"Building A\"}").statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), send("DELETE", "/customers/13", token, null).statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), send("PATCH", "/customers/13/reactivate", token, null).statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), send("PATCH", "/customers/13/cpf", token,
                "{\"cpf\":\"606.884.650-48\"}").statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), send("POST", "/customers/invites", token,
                "{\"email\":\"invite@mail.com\"}").statusCode());
    }

    @Test
    void technicianSeesActiveCustomersButNotDeactivated() throws Exception {
        String token = login("linus@mail.com", "234");

        assertEquals(HttpStatus.OK.value(), send("GET", "/customers", token, null).statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), send("GET", "/customers?active=false", token, null).statusCode());
    }

    @Test
    void adminSeesDeactivatedCustomers() throws Exception {
        String token = login("higor@mail.com", "123");

        assertEquals(HttpStatus.OK.value(), send("GET", "/customers?active=false", token, null).statusCode());
    }

    @Test
    void customerSeesOnlyOwnTickets() throws Exception {
        String token = login("torvalds@mail.com", "abc");

        HttpResponse<String> list = send("GET", "/tickets", token, null);
        assertEquals(HttpStatus.OK.value(), list.statusCode());
        assertTrue(list.body().contains("ticket 01"));
        assertFalse(list.body().contains("ticket 02"));
        assertEquals(HttpStatus.OK.value(), send("GET", "/tickets/1", token, null).statusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), send("GET", "/tickets/2", token, null).statusCode());
    }

    @Test
    void customerGetsTechnicianSummaryWithoutPrivateData() throws Exception {
        String token = login("torvalds@mail.com", "abc");

        HttpResponse<String> summary = send("GET", "/technicians/summary", token, null);
        assertEquals(HttpStatus.OK.value(), summary.statusCode());
        assertFalse(summary.body().contains("cpf"));
        assertFalse(summary.body().contains("@mail.com"));
        assertEquals(HttpStatus.FORBIDDEN.value(), send("GET", "/technicians", token, null).statusCode());
    }

    private String login(String email, String password) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/login"))
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(HttpStatus.OK.value(), response.statusCode());
        return response.headers().firstValue(HttpHeaders.AUTHORIZATION).orElseThrow();
    }

    private HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header(HttpHeaders.AUTHORIZATION, token)
                .header(HttpHeaders.CONTENT_TYPE, "application/json");
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
