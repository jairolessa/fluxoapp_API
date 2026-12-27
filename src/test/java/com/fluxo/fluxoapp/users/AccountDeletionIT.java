package com.fluxo.fluxoapp.users;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AccountDeletionIT {

    @LocalServerPort int port;
    final HttpClient http = HttpClient.newHttpClient();

    HttpResponse<String> send(String method, String path, String token, String json) throws Exception {
        var b = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json; charset=UTF-8");
        if (token != null) b.header("Authorization", "Bearer " + token);
        b.method(method, json == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        return http.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    static String register(String email, String termsVersion) {
        String version = termsVersion == null ? "" : ",\"termsVersion\":\"" + termsVersion + "\"";
        return """
                {"fullName":"Teste","email":"%s","password":"senha1234","acceptedTerms":true%s}""".formatted(email, version);
    }

    String token(HttpResponse<String> response) {
        Matcher m = Pattern.compile("\"accessToken\":\"([^\"]+)\"").matcher(response.body());
        assertTrue(m.find(), response.body());
        return m.group(1);
    }

    @Test
    void rejectsOutdatedTermsVersionAndAcceptsCurrent() throws Exception {
        String email = "terms-" + UUID.randomUUID() + "@exemplo.com";
        assertEquals(400, send("POST", "/api/v1/auth/register", null, register(email, "1999-01")).statusCode());
        assertEquals(201, send("POST", "/api/v1/auth/register", null, register(email, "2026-11")).statusCode());
        assertEquals(201, send("POST", "/api/v1/auth/register", null, register("sem-" + UUID.randomUUID() + "@exemplo.com", null)).statusCode());
    }

    @Test
    void deletesAccountAndAllItsData() throws Exception {
        String email = "del-" + UUID.randomUUID() + "@exemplo.com";
        String token = token(send("POST", "/api/v1/auth/register", null, register(email, "2026-11")));
        String other = token(send("POST", "/api/v1/auth/register", null, register("outro-" + UUID.randomUUID() + "@exemplo.com", "2026-11")));

        assertEquals(201, send("POST", "/api/v1/transactions", token, """
                {"type":"expense","category":"Lazer","description":"Cinema","amountInCents":3000,"occurredAt":"2026-11-12T20:00:00Z"}""").statusCode());
        assertEquals(200, send("PUT", "/api/v1/budget", token, "{\"limits\":{\"Lazer\":30000}}").statusCode());
        assertEquals(201, send("POST", "/api/v1/transactions", other, """
                {"type":"income","category":"Salário","description":"Salário","amountInCents":500000,"occurredAt":"2026-11-05T12:00:00Z"}""").statusCode());

        assertEquals(201, send("POST", "/api/v1/categories", token, "{\"type\":\"expense\",\"name\":\"Pets\"}").statusCode());

        assertEquals(400, send("POST", "/api/v1/users/me/deletion", token, "{\"password\":\"senhaErrada1\"}").statusCode());
        assertEquals(200, send("GET", "/api/v1/users/me", token, null).statusCode());

        assertEquals(204, send("POST", "/api/v1/users/me/deletion", token, "{\"password\":\"senha1234\"}").statusCode());

        assertEquals(401, send("GET", "/api/v1/users/me", token, null).statusCode());
        assertEquals(401, send("POST", "/api/v1/auth/login", null,
                "{\"email\":\"" + email + "\",\"password\":\"senha1234\"}").statusCode());

        String list = send("GET", "/api/v1/transactions", other, null).body();
        assertTrue(list.contains("Salário"), "dados de outros usuários não podem ser afetados");
        assertFalse(list.contains("Cinema"));

        assertEquals(201, send("POST", "/api/v1/auth/register", null, register(email, "2026-11")).statusCode());
    }
}
