-- V2: rotating refresh tokens (ADR-0005). Only a hash of each token is stored.
-- A "family" is one login: every rotation of that login shares its family_id.

CREATE TABLE refresh_tokens (
    id                uuid        PRIMARY KEY,
    user_id           uuid        NOT NULL,
    family_id         uuid        NOT NULL,
    token_hash        text        NOT NULL,
    created_at        timestamptz NOT NULL,
    expires_at        timestamptz NOT NULL,
    family_expires_at timestamptz NOT NULL,
    used_at           timestamptz,
    revoked_at        timestamptz,
    CONSTRAINT uq_refresh_tokens_hash UNIQUE (token_hash),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT ck_refresh_tokens_expiry CHECK (expires_at <= family_expires_at)
);

CREATE INDEX ix_refresh_tokens_family ON refresh_tokens (family_id);
CREATE INDEX ix_refresh_tokens_user ON refresh_tokens (user_id);
