package com.fluxo.fluxoapp.categories;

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
class CategoryFlowIT {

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

    static String find(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        assertTrue(m.find(), regex + " ausente em " + text);
        return m.group(1);
    }

    String newUserToken() throws Exception {
        var r = send("POST", "/api/v1/auth/register", null, """
                {"fullName":"Teste","email":"c-%s@exemplo.com","password":"senha1234","acceptedTerms":true}"""
                .formatted(UUID.randomUUID()));
        assertEquals(201, r.statusCode());
        return find(r.body(), "\"accessToken\":\"([^\"]+)\"");
    }

    String categoryId(String token, String name) throws Exception {
        var list = send("GET", "/api/v1/categories", token, null);
        return find(list.body(), "\"id\":\"([^\"]+)\",\"type\":\"expense\",\"name\":\"" + name + "\"");
    }

    static String create(String name) {
        return """
                {"type":"expense","name":"%s"}""".formatted(name);
    }

    @Test
    void renameAndDeleteCarryTransactionsAndBudget() throws Exception {
        String token = newUserToken();
        assertEquals(201, send("POST", "/api/v1/transactions", token, """
                {"type":"expense","category":"Lazer","description":"Cinema","amountInCents":3000,"occurredAt":"2026-11-12T20:00:00Z"}""").statusCode());
        assertEquals(200, send("PUT", "/api/v1/budget", token, "{\"limits\":{\"Lazer\":30000}}").statusCode());

        String id = categoryId(token, "Lazer");
        assertEquals(200, send("PATCH", "/api/v1/categories/" + id, token, "{\"name\":\"Diversão\"}").statusCode());
        assertTrue(send("GET", "/api/v1/transactions", token, null).body().contains("\"category\":\"Diversão\""));
        assertTrue(send("GET", "/api/v1/budget", token, null).body().contains("\"Diversão\":30000"));

        assertEquals(204, send("DELETE", "/api/v1/categories/" + id, token, null).statusCode());
        assertTrue(send("GET", "/api/v1/transactions", token, null).body().contains("\"category\":\"Outros\""));
        assertFalse(send("GET", "/api/v1/budget", token, null).body().contains("Diversão"));
    }

    @Test
    void limitDuplicatesFixedAndIsolation() throws Exception {
        String token = newUserToken();
        String other = newUserToken();

        assertEquals(409, send("POST", "/api/v1/categories", token, create("lazer")).statusCode());
        for (int i = 1; i <= 6; i++) { // 6 padrão + 6 = 12
            assertEquals(201, send("POST", "/api/v1/categories", token, create("Extra " + i)).statusCode());
        }
        assertEquals(400, send("POST", "/api/v1/categories", token, create("Treze")).statusCode());

        assertEquals(400, send("DELETE", "/api/v1/categories/" + categoryId(token, "Outros"), token, null).statusCode());
        assertEquals(404, send("DELETE", "/api/v1/categories/" + categoryId(token, "Lazer"), other, null).statusCode());
        assertFalse(send("GET", "/api/v1/categories", other, null).body().contains("Extra 1"));
    }
}
