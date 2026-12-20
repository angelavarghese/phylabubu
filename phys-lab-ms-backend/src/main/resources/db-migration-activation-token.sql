CREATE TABLE IF NOT EXISTS account_activation_tokens (
    token_hash VARCHAR(64) PRIMARY KEY,
    account_role VARCHAR(16) NOT NULL,
    account_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_activation_account_expiry
    ON account_activation_tokens (account_role, account_id, expires_at);
