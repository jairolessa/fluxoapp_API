package com.fluxo.fluxoapp.shared.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

/** Usado quando nenhum servidor SMTP está configurado: o conteúdo do e-mail aparece no log da aplicação. */
@Component
@ConditionalOnExpression("'${spring.mail.host:}'.isEmpty()")
public class LoggingEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailSender.class);

    @Override
    public void send(String to, String subject, String body) {
        log.info("E-mail (não enviado, SMTP não configurado) para {} | {} | {}", to, subject, body);
    }
}
