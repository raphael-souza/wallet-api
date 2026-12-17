CREATE TABLE webhook_events (
  id UUID PRIMARY KEY,
  event_id character varying(255),
  event_type character varying(100) NOT NULL,
  wallet_id UUID,
  transfer_id UUID,
  direction character varying(50),
  action character varying(100) NOT NULL,
  message text NOT NULL,
  payload jsonb NOT NULL,
  processing_status character varying(30) NOT NULL DEFAULT 'received',
  processing_result jsonb,
  error_message text,
  received_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
  processed_at TIMESTAMP WITH TIME ZONE,
  created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),

  CONSTRAINT uq_webhook_events_event_id
    UNIQUE (event_id),

  CONSTRAINT fk_webhook_events_wallet
    FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE SET NULL,

  CONSTRAINT fk_webhook_events_transfer
    FOREIGN KEY (transfer_id) REFERENCES transfers(id) ON DELETE SET NULL
);

CREATE INDEX idx_webhook_events_wallet_id ON webhook_events(wallet_id);
CREATE INDEX idx_webhook_events_transfer_id ON webhook_events(transfer_id);
