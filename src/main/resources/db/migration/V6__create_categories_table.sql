CREATE TABLE categories (
    id          UUID                     NOT NULL,
    user_id     UUID                     NOT NULL,
    type        VARCHAR(10)              NOT NULL,
    name        VARCHAR(30)              NOT NULL,
    sort_order  INTEGER                  NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uq_categories_user_type_name UNIQUE (user_id, type, name),
    CONSTRAINT ck_categories_type CHECK (type IN ('INCOME', 'EXPENSE'))
);
