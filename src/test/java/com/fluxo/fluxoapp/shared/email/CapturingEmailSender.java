package com.fluxo.fluxoapp.shared.email;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Primary
@Profile("test")
public class CapturingEmailSender implements EmailSender {

    public static final Map<String, String> LAST_BODY_BY_RECIPIENT = new ConcurrentHashMap<>();

    @Override
    public void send(String to, String subject, String body) {
        LAST_BODY_BY_RECIPIENT.put(to, body);
    }
}
