CREATE TABLE transactions (
    id            UUID                     NOT NULL,
    user_id       UUID                     NOT NULL,
    type          VARCHAR(10)              NOT NULL,
    category      VARCHAR(50)              NOT NULL,
    description   VARCHAR(120)             NOT NULL,
    amount_cents  BIGINT                   NOT NULL,
    occurred_at   TIMESTAMP WITH TIME ZONE NOT NULL,
    version       BIGINT                   NOT NULL DEFAULT 0,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_transactions PRIMARY KEY (id),
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_transactions_type CHECK (type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT ck_transactions_amount CHECK (amount_cents > 0)
);

CREATE INDEX ix_transactions_user_occurred ON transactions (user_id, occurred_at DESC);
