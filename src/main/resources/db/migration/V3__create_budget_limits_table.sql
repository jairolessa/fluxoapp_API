CREATE TABLE budget_limits (
    id          UUID                     NOT NULL,
    user_id     UUID                     NOT NULL,
    category    VARCHAR(50)              NOT NULL,
    limit_cents BIGINT                   NOT NULL,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_budget_limits PRIMARY KEY (id),
    CONSTRAINT fk_budget_limits_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uq_budget_limits_user_category UNIQUE (user_id, category),
    CONSTRAINT ck_budget_limits_amount CHECK (limit_cents >= 0)
);
