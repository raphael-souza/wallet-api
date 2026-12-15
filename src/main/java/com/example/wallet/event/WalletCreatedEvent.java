package com.example.wallet.event;

import java.time.Instant;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Collections;

public final class WalletCreatedEvent implements DomainEvent {
  private final Long walletId;
  private final Set<String> initialAssets;
  private final Instant occurredAt;

  public WalletCreatedEvent(Long walletId, Set<String> initialAssets) {
    this.walletId = walletId;
    this.initialAssets = initialAssets == null ? Collections.emptySet()
        : Collections.unmodifiableSet(
            new LinkedHashSet<>(initialAssets));
    this.occurredAt = Instant.now();
  }

  public Long getWalletId() {
    return walletId;
  }

  public Set<String> getInitialAssets() {
    return initialAssets;
  }

  @Override
  public Instant getOccurredAt() {
    return occurredAt;
  }
}
