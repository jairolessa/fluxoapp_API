package com.fluxo.fluxoapp.shared.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Fora de produção o e-mail não é enviado: o conteúdo aparece no console da aplicação. */
@Component
@Profile("!prod")
public class LoggingEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailSender.class);

    @Override
    public void send(String to, String subject, String body) {
        log.info("E-mail (não enviado, perfil sem SMTP) para {} | {} | {}", to, subject, body);
    }
}
