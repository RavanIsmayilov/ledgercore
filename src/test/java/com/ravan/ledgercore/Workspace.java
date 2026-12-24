package com.ravan.ledgercore;

import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

final class Workspace {

    private static final String PASSWORD = "correct-horse-battery";

    private final TestRestTemplate http;
    private final HttpHeaders headers = new HttpHeaders();
    private final String email = "user-" + UUID.randomUUID() + "@example.com";
    private final String path;

    Workspace(TestRestTemplate http) {
        this.http = http;
        send(HttpMethod.POST, "/api/v1/auth/register",
                Map.of("email", email, "password", PASSWORD, "fullName", "Test User"));
        headers.setBearerAuth(logIn().get("accessToken").asString());
        String slug = "ws-" + UUID.randomUUID().toString().substring(0, 12);
        path = "/api/v1/tenants/" + ok(send(HttpMethod.POST, "/api/v1/tenants",
                Map.of("name", slug, "slug", slug, "baseCurrency", "USD"))).get("id").asString();
    }

    JsonNode logIn() {
        return ok(send(HttpMethod.POST, "/api/v1/auth/login", Map.of("email", email, "password", PASSWORD)));
    }

    String email() {
        return email;
    }

    String path() {
        return path;
    }

    String openAccount(String name, String type) {
        return ok(post("/accounts", Map.of("name", name, "type", type, "currency", "USD"))).get("id").asString();
    }

    ResponseEntity<JsonNode> transfer(String debited, String credited, String debit, String credit, String key) {
        return post(key, "/transactions", Map.of("description", "Transfer " + key, "entries", List.of(
                line(debited, "DEBIT", debit), line(credited, "CREDIT", credit))));
    }

    ResponseEntity<JsonNode> transfer(String debited, String credited, String amount) {
        return transfer(debited, credited, amount, amount, UUID.randomUUID().toString());
    }

    ResponseEntity<JsonNode> reverse(String transactionId) {
        return post(UUID.randomUUID().toString(), "/transactions/" + transactionId + "/reversals", Map.of("reason", "Entered twice"));
    }

    ResponseEntity<JsonNode> post(String resource, Object body) {
        return send(HttpMethod.POST, path + resource, body);
    }

    private ResponseEntity<JsonNode> post(String idempotencyKey, String resource, Object body) {
        HttpHeaders keyed = HttpHeaders.copyOf(headers);
        keyed.set("Idempotency-Key", idempotencyKey);
        return http.exchange(path + resource, HttpMethod.POST, new HttpEntity<>(body, keyed), JsonNode.class);
    }

    JsonNode get(String resource) {
        return ok(send(HttpMethod.GET, path + resource, null));
    }

    ResponseEntity<JsonNode> send(HttpMethod method, String url, Object body) {
        return http.exchange(url, method, new HttpEntity<>(body, headers), JsonNode.class);
    }

    static JsonNode ok(ResponseEntity<JsonNode> response) {
        assertThat(response.getStatusCode().is2xxSuccessful()).as("%s", response).isTrue();
        return response.getBody();
    }

    private static Map<String, String> line(String account, String direction, String amount) {
        return Map.of("accountId", account, "direction", direction, "amount", amount, "currency", "USD");
    }
}
