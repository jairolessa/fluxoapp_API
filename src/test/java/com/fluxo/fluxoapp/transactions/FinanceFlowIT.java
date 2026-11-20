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
class FinanceFlowIT {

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

    String newUserToken() throws Exception {
        String email = "u-" + UUID.randomUUID() + "@exemplo.com";
        var r = send("POST", "/api/v1/auth/register", null, """
                {"fullName":"Teste","email":"%s","password":"senha1234","acceptedTerms":true}""".formatted(email));
        assertEquals(201, r.statusCode());
        return field(r.body(), "accessToken");
    }

    static String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\":\"([^\"]+)\"").matcher(json);
        assertTrue(m.find(), "campo ausente: " + name + " em " + json);
        return m.group(1);
    }

    static String tx(String type, String category, String description, long cents, String at) {
        return """
                {"type":"%s","category":"%s","description":"%s","amountInCents":%d,"occurredAt":"%s"}"""
                .formatted(type, category, description, cents, at);
    }

    @Test
    void transactionLifecycle() throws Exception {
        String token = newUserToken();

        var older = send("POST", "/api/v1/transactions", token, tx("expense", "Alimentação", "Mercado antigo", 4590, "2026-11-10T12:00:00Z"));
        assertEquals(201, older.statusCode());
        assertTrue(older.body().contains("\"type\":\"expense\""));
        assertTrue(older.body().contains("\"amountInCents\":4590"));
        assertTrue(older.body().contains("2026-11-10T12:00:00Z"), older.body());
        String olderId = field(older.body(), "id");

        assertEquals(201, send("POST", "/api/v1/transactions", token, tx("income", "Salário", "Salário novembro", 500000, "2026-11-20T10:00:00Z")).statusCode());

        var list = send("GET", "/api/v1/transactions", token, null);
        assertEquals(200, list.statusCode());
        assertTrue(list.body().indexOf("Salário novembro") < list.body().indexOf("Mercado antigo"), "mais recente primeiro");

        var filtered = send("GET", "/api/v1/transactions?from=2026-11-15T00:00:00Z", token, null);
        assertTrue(filtered.body().contains("Salário novembro"));
        assertTrue(!filtered.body().contains("Mercado antigo"));

        var patched = send("PATCH", "/api/v1/transactions/" + olderId, token, "{\"category\":\"Lazer\"}");
        assertEquals(200, patched.statusCode());
        assertTrue(patched.body().contains("\"category\":\"Lazer\""));

        assertEquals(400, send("PATCH", "/api/v1/transactions/" + olderId, token, "{\"category\":\"Salário\"}").statusCode());

        assertEquals(204, send("DELETE", "/api/v1/transactions/" + olderId, token, null).statusCode());
        assertEquals(404, send("DELETE", "/api/v1/transactions/" + olderId, token, null).statusCode());
    }

    @Test
    void validationAndIsolation() throws Exception {
        String token = newUserToken();
        String other = newUserToken();

        assertEquals(400, send("POST", "/api/v1/transactions", token, tx("expense", "Salário", "Categoria errada", 100, "2026-11-10T12:00:00Z")).statusCode());
        assertEquals(400, send("POST", "/api/v1/transactions", token, tx("expense", "Lazer", "Valor zero", 0, "2026-11-10T12:00:00Z")).statusCode());
        assertEquals(400, send("POST", "/api/v1/transactions", token, tx("transfer", "Lazer", "Tipo inválido", 100, "2026-11-10T12:00:00Z")).statusCode());
        assertEquals(401, send("GET", "/api/v1/transactions", null, null).statusCode());
        assertEquals(400, send("GET", "/api/v1/transactions?from=ontem", token, null).statusCode());

        var created = send("POST", "/api/v1/transactions", token, tx("expense", "Lazer", "Cinema", 3000, "2026-11-12T20:00:00Z"));
        String id = field(created.body(), "id");

        assertEquals(404, send("DELETE", "/api/v1/transactions/" + id, other, null).statusCode());
        assertEquals(404, send("PATCH", "/api/v1/transactions/" + id, other, "{\"category\":\"Outros\"}").statusCode());
        assertTrue(!send("GET", "/api/v1/transactions", other, null).body().contains("Cinema"));
    }

    @Test
    void budgetFlow() throws Exception {
        String token = newUserToken();

        var empty = send("GET", "/api/v1/budget", token, null);
        assertEquals(200, empty.statusCode());
        assertTrue(empty.body().contains("\"limits\":null"), empty.body());

        var saved = send("PUT", "/api/v1/budget", token, "{\"limits\":{\"Alimentação\":150000,\"Lazer\":25000}}");
        assertEquals(200, saved.statusCode());
        assertTrue(saved.body().contains("\"Alimentação\":150000"));

        var replaced = send("PUT", "/api/v1/budget", token, "{\"limits\":{\"Lazer\":30000}}");
        assertEquals(200, replaced.statusCode());

        var current = send("GET", "/api/v1/budget", token, null);
        assertTrue(current.body().contains("\"Lazer\":30000"));
        assertTrue(!current.body().contains("Alimentação"));

        assertEquals(400, send("PUT", "/api/v1/budget", token, "{\"limits\":{\"Salário\":100}}").statusCode());
        assertEquals(400, send("PUT", "/api/v1/budget", token, "{\"limits\":{\"Lazer\":-5}}").statusCode());
        assertEquals(401, send("GET", "/api/v1/budget", null, null).statusCode());
    }
}
