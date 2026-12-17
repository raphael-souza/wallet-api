package com.example.webhookEvent.event;

import com.example.shared.event.DomainEvent;
import java.time.Instant;
import java.util.UUID;

public final class TransferCompleted implements DomainEvent {

  private final UUID webhookEventId;
  private final UUID walletId;
  private final UUID transferId;
  private final Instant occurredAt;

  public TransferCompleted(UUID webhookEventId, UUID walletId, UUID transferId) {
    this.webhookEventId = webhookEventId;
    this.walletId = walletId;
    this.transferId = transferId;
    this.occurredAt = Instant.now();
  }

  public UUID getWebhookEventId() {
    return webhookEventId;
  }

  public UUID getWalletId() {
    return walletId;
  }

  public UUID getTransferId() {
    return transferId;
  }

  @Override
  public Instant getOccurredAt() {
    return occurredAt;
  }
}
