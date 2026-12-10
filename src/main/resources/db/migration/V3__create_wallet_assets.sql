CREATE TABLE wallet_assets (
  id UUID PRIMARY KEY,
  wallet_id UUID NOT NULL,
  token VARCHAR(20) NOT NULL,
  balance NUMERIC(36, 18) NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT fk_wallet_assets_wallet
      FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE,

  CONSTRAINT uq_wallet_assets_wallet_token
      UNIQUE (wallet_id, token)
);