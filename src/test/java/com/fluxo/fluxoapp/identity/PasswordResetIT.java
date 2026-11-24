package com.fluxo.fluxoapp.identity;

import com.fluxo.fluxoapp.shared.email.CapturingEmailSender;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PasswordResetIT {

    @LocalServerPort int port;
    final HttpClient http = HttpClient.newHttpClient();

    HttpResponse<String> post(String path, String json) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    String register(String email) throws Exception {
        assertEquals(201, post("/api/v1/auth/register", """
                {"fullName":"Maria","email":"%s","password":"senha1234","acceptedTerms":true}""".formatted(email)).statusCode());
        return email;
    }

    String waitForCode(String email) throws Exception {
        for (int i = 0; i < 60; i++) {
            String body = CapturingEmailSender.LAST_BODY_BY_RECIPIENT.get(email);
            if (body != null) {
                Matcher m = Pattern.compile("\\b(\\d{6})\\b").matcher(body);
                if (m.find()) return m.group(1);
            }
            Thread.sleep(100);
        }
        assertNotNull(null, "e-mail com código não foi enviado");
        return null;
    }

    int login(String email, String password) throws Exception {
        return post("/api/v1/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)).statusCode();
    }

    @Test
    void resetsPasswordWithEmailedCode() throws Exception {
        String email = register("reset-" + UUID.randomUUID() + "@exemplo.com");

        assertEquals(202, post("/api/v1/auth/forgot-password", "{\"email\":\"" + email + "\"}").statusCode());
        String code = waitForCode(email);

        assertEquals(204, post("/api/v1/auth/reset-password",
                "{\"email\":\"%s\",\"code\":\"%s\",\"newPassword\":\"novaSenha99\"}".formatted(email, code)).statusCode());

        assertEquals(200, login(email, "novaSenha99"));
        assertEquals(401, login(email, "senha1234"));

        assertEquals(400, post("/api/v1/auth/reset-password",
                "{\"email\":\"%s\",\"code\":\"%s\",\"newPassword\":\"outraSenha1\"}".formatted(email, code)).statusCode());
    }

    @Test
    void rejectsWrongCodeAndHidesUnknownEmail() throws Exception {
        String email = register("wrong-" + UUID.randomUUID() + "@exemplo.com");
        assertEquals(202, post("/api/v1/auth/forgot-password", "{\"email\":\"" + email + "\"}").statusCode());
        String code = waitForCode(email);
        String wrong = code.equals("000000") ? "111111" : "000000";

        assertEquals(400, post("/api/v1/auth/reset-password",
                "{\"email\":\"%s\",\"code\":\"%s\",\"newPassword\":\"novaSenha99\"}".formatted(email, wrong)).statusCode());
        assertEquals(200, login(email, "senha1234"));

        assertEquals(202, post("/api/v1/auth/forgot-password", "{\"email\":\"ninguem-" + UUID.randomUUID() + "@exemplo.com\"}").statusCode());
        assertEquals(400, post("/api/v1/auth/reset-password",
                "{\"email\":\"ninguem@exemplo.com\",\"code\":\"123456\",\"newPassword\":\"novaSenha99\"}").statusCode());
    }

    @Test
    void locksCodeAfterFiveWrongAttempts() throws Exception {
        String email = register("lock-" + UUID.randomUUID() + "@exemplo.com");
        post("/api/v1/auth/forgot-password", "{\"email\":\"" + email + "\"}");
        String code = waitForCode(email);
        String wrong = code.equals("000000") ? "111111" : "000000";

        for (int i = 0; i < 5; i++) {
            assertEquals(400, post("/api/v1/auth/reset-password",
                    "{\"email\":\"%s\",\"code\":\"%s\",\"newPassword\":\"novaSenha99\"}".formatted(email, wrong)).statusCode());
        }
        assertEquals(400, post("/api/v1/auth/reset-password",
                "{\"email\":\"%s\",\"code\":\"%s\",\"newPassword\":\"novaSenha99\"}".formatted(email, code)).statusCode());
        assertEquals(200, login(email, "senha1234"));
    }
}
