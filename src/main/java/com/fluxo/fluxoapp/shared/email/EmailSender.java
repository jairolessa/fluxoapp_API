package com.fluxo.fluxoapp.shared.email;

public interface EmailSender {
    void send(String to, String subject, String body);
}
