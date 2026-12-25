package com.ravan.ledgercore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import tools.jackson.databind.JsonNode;

import java.util.Map;

import static com.ravan.ledgercore.Workspace.ok;
import static org.assertj.core.api.Assertions.assertThat;

@ApiTest
class AccessApiTest {

    @Autowired
    private TestRestTemplate http;

    @Test
    void aRequestWithoutATokenIsUnauthorized() {
        assertThat(http.getForEntity("/api/v1/users/me", Void.class).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void anotherWorkspaceIsClosed() {
        Workspace owner = new Workspace(http);
        Workspace stranger = new Workspace(http);

        assertThat(stranger.send(HttpMethod.GET, owner.path() + "/accounts", null).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(ok(stranger.send(HttpMethod.GET, "/api/v1/tenants", null))).hasSize(1);
    }

    @Test
    void anAdminCannotBecomeAnOwner() {
        Workspace owner = new Workspace(http);
        Workspace admin = new Workspace(http);
        String membership = ok(owner.post("/memberships", Map.of("email", admin.email(), "role", "ADMIN")))
                .get("id").asString();

        var response = admin.send(HttpMethod.PATCH, owner.path() + "/memberships/" + membership + "?role=OWNER", null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void reusingARefreshTokenEndsEverySession() {
        Workspace workspace = new Workspace(http);
        String first = workspace.logIn().get("refreshToken").asString();
        String second = refresh(workspace, first).get("refreshToken").asString();

        assertThat(refreshStatus(workspace, first)).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(refreshStatus(workspace, second)).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void mistakesInARequestAreClientErrors() {
        Workspace workspace = new Workspace(http);

        assertThat(status(workspace, "/accounts?sort=unknown")).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(status(workspace, "/transactions/not-an-id")).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(status(workspace, "/unknown")).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(workspace.post("/accounts", Map.of("name", "Cash", "type", "GOLD", "currency", "USD"))
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private static HttpStatusCode status(Workspace workspace, String resource) {
        return workspace.send(HttpMethod.GET, workspace.path() + resource, null).getStatusCode();
    }

    private static JsonNode refresh(Workspace workspace, String token) {
        return ok(workspace.send(HttpMethod.POST, "/api/v1/auth/refresh", Map.of("refreshToken", token)));
    }

    private static HttpStatusCode refreshStatus(Workspace workspace, String token) {
        return workspace.send(HttpMethod.POST, "/api/v1/auth/refresh", Map.of("refreshToken", token)).getStatusCode();
    }
}
