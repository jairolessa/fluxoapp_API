package com.fluxo.fluxoapp.users.service;

import com.fluxo.fluxoapp.shared.web.ApiException;
import com.fluxo.fluxoapp.users.domain.User;
import com.fluxo.fluxoapp.users.event.UserDeletedEvent;
import com.fluxo.fluxoapp.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final ApplicationEventPublisher events;

    public UserService(UserRepository users, PasswordEncoder encoder, ApplicationEventPublisher events) {
        this.users = users;
        this.encoder = encoder;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public User get(UUID id) {
        return users.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "USER_NOT_FOUND", "Sessão inválida"));
    }

    @Transactional
    public User changePreferredName(UUID id, String preferredName) {
        User user = get(id);
        user.changePreferredName(preferredName);
        return user;
    }

    /** Exclusão definitiva (LGPD, art. 18, VI). Exige a senha para evitar exclusão por sessão esquecida aberta. */
    @Transactional
    public void deleteAccount(UUID id, String password) {
        User user = get(id);
        if (!encoder.matches(password, user.getPasswordHash())) {
            // 400 e não 401: o app trata 401 como sessão expirada e deslogaria o usuário.
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD", "Senha incorreta");
        }
        events.publishEvent(new UserDeletedEvent(id));
        users.deleteById(id);
        log.info("Conta excluída: {}", id);
    }
}
