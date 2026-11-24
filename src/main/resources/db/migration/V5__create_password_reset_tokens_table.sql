CREATE TABLE password_reset_tokens (
    id          UUID                     NOT NULL,
    user_id     UUID                     NOT NULL,
    code_hash   VARCHAR(100)             NOT NULL,
    attempts    INTEGER                  NOT NULL DEFAULT 0,
    expires_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_password_reset_tokens PRIMARY KEY (id),
    CONSTRAINT fk_password_reset_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX ix_password_reset_tokens_user ON password_reset_tokens (user_id);
