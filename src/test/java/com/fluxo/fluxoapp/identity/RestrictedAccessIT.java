package com.fluxo.fluxoapp.identity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.registration.allowed-emails=dono@exemplo.com",
        "app.cors.allowed-origins=https://fluxo.exemplo.app"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RestrictedAccessIT {

    @Autowired
    MockMvc mvc;

    private static String body(String email) {
        return """
                {"fullName":"Pessoa Teste","email":"%s","password":"SenhaForte#123","acceptedTerms":true}
                """.formatted(email);
    }

    @Test
    void apenasEmailsLiberadosSeCadastram() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(body("estranho@exemplo.com"))).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(body("Dono@Exemplo.com"))).andExpect(status().isCreated());
    }

    @Test
    void corsAceitaSomenteAOrigemConfigurada() throws Exception {
        mvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "https://fluxo.exemplo.app")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().string("Access-Control-Allow-Origin", "https://fluxo.exemplo.app"));
        mvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "https://outro.exemplo.app")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
