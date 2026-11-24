package com.fluxo.fluxoapp.identity.service;

import com.fluxo.fluxoapp.identity.domain.PasswordResetToken;
import com.fluxo.fluxoapp.identity.repository.PasswordResetTokenRepository;
import com.fluxo.fluxoapp.shared.email.EmailSender;
import com.fluxo.fluxoapp.shared.web.ApiException;
import com.fluxo.fluxoapp.users.domain.User;
import com.fluxo.fluxoapp.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);

    private static final Duration CODE_TTL = Duration.ofMinutes(15);
    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
    private static final int MAX_ATTEMPTS = 5;

    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final EmailSender emailSender;
    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(UserRepository users, PasswordResetTokenRepository tokens,
                                PasswordEncoder encoder, EmailSender emailSender) {
        this.users = users;
        this.tokens = tokens;
        this.encoder = encoder;
        this.emailSender = emailSender;
    }

    /** Responde igual exista ou não a conta, para não revelar quais e-mails estão cadastrados. */
    @Transactional
    public void requestCode(String rawEmail) {
        String email = User.normalizeEmail(rawEmail);
        Optional<User> found = users.findByEmail(email).filter(u -> u.getStatus() == User.Status.ACTIVE);
        if (found.isEmpty()) {
            return;
        }
        User user = found.get();
        Instant now = Instant.now();

        Optional<PasswordResetToken> last = tokens.findFirstByUserIdOrderByCreatedAtDesc(user.getId());
        if (last.isPresent() && last.get().getCreatedAt().plus(RESEND_COOLDOWN).isAfter(now)) {
            return;
        }

        String code = "%06d".formatted(random.nextInt(1_000_000));
        tokens.deleteAllByUserId(user.getId());
        tokens.save(new PasswordResetToken(user.getId(), encoder.encode(code), now.plus(CODE_TTL)));

        String body = "Seu código para redefinir a senha do Fluxo é " + code
                + ". Ele vale por 15 minutos. Se você não pediu, ignore este e-mail.";
        CompletableFuture.runAsync(() -> {
            try {
                emailSender.send(user.getEmail(), "Código para redefinir sua senha", body);
            } catch (RuntimeException e) {
                log.error("Falha ao enviar e-mail de redefinição de senha", e);
            }
        });
    }

    // noRollbackFor: a tentativa errada precisa ser gravada mesmo quando devolvemos o erro.
    @Transactional(noRollbackFor = ApiException.class)
    public void resetPassword(String rawEmail, String code, String newPassword) {
        User user = users.findByEmail(User.normalizeEmail(rawEmail)).orElseThrow(PasswordResetService::invalid);
        PasswordResetToken token = tokens.findFirstByUserIdOrderByCreatedAtDesc(user.getId())
                .orElseThrow(PasswordResetService::invalid);

        if (token.isExpired(Instant.now()) || token.getAttempts() >= MAX_ATTEMPTS) {
            throw invalid();
        }
        if (!encoder.matches(code, token.getCodeHash())) {
            token.registerFailedAttempt();
            throw invalid();
        }

        user.changePasswordHash(encoder.encode(newPassword));
        tokens.deleteAllByUserId(user.getId());
    }

    private static ApiException invalid() {
        return new ApiException(HttpStatus.BAD_REQUEST, "INVALID_RESET_CODE", "Código inválido ou expirado");
    }
}
