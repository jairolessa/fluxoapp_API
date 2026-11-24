package com.fluxo.fluxoapp.transactions;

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
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class LocationFlowIT {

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

    String token() throws Exception {
        var r = send("POST", "/api/v1/auth/register", null, """
                {"fullName":"Teste","email":"loc-%s@exemplo.com","password":"senha1234","acceptedTerms":true}""".formatted(UUID.randomUUID()));
        Matcher m = Pattern.compile("\"accessToken\":\"([^\"]+)\"").matcher(r.body());
        assertTrue(m.find());
        return m.group(1);
    }

    static String tx(String location) {
        return """
                {"type":"expense","category":"Lazer","description":"Cinema","amountInCents":3000,"occurredAt":"2026-11-12T20:00:00Z"%s}"""
                .formatted(location);
    }

    @Test
    void storesAndReturnsLocation() throws Exception {
        String token = token();

        var created = send("POST", "/api/v1/transactions", token,
                tx(",\"location\":{\"latitude\":-9.66599,\"longitude\":-35.73528,\"label\":\"Rua do Comércio, 10 · Centro\"}"));
        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("\"latitude\":-9.66599"), created.body());

        var list = send("GET", "/api/v1/transactions", token, null);
        assertTrue(list.body().contains("Rua do Comércio, 10 · Centro"), list.body());
    }

    @Test
    void locationIsOptionalAndValidated() throws Exception {
        String token = token();

        var without = send("POST", "/api/v1/transactions", token, tx(""));
        assertEquals(201, without.statusCode());
        assertTrue(without.body().contains("\"location\":null"), without.body());

        assertEquals(400, send("POST", "/api/v1/transactions", token,
                tx(",\"location\":{\"latitude\":120,\"longitude\":-35.7}")).statusCode());
        assertEquals(400, send("POST", "/api/v1/transactions", token,
                tx(",\"location\":{\"latitude\":-9.6}")).statusCode());
    }
}
