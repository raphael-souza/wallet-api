package com.example.wallet.event;

import java.time.Instant;

public interface DomainEvent {
  Instant getOccurredAt();
}
