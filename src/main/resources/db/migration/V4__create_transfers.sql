CREATE TABLE transfers (
  id UUID PRIMARY KEY,
  wallet_id UUID NOT NULL,
  status VARCHAR(50) NOT NULL DEFAULT 'pending',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  confirmed_at TIMESTAMP WITH TIME ZONE, 
  source_wallet_id uuid NOT NULL, 
  destination_wallet_id uuid, 
  destination_address character varying(255) NOT NULL, 
  coin character varying(50) NOT NULL DEFAULT 'ttrx', 
  network character varying(20) NOT NULL DEFAULT 'test', 
  amount numeric(36,18) NOT NULL, 
  bitgo_transfer_id character varying(255) NOT NULL, 
  CONSTRAINT fk_transfers_wallet
    FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE
);

CREATE INDEX idx_transfers_wallet_id ON transfers(wallet_id);

           