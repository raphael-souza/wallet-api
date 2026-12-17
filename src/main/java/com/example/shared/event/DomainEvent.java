package com.example.shared.event;

import java.time.Instant;

public interface DomainEvent {
  Instant getOccurredAt();
}
