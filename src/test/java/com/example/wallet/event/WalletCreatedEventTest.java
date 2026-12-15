package com.example.wallet.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class WalletCreatedEventTest {

  @Test
  void shouldCreateImmutableEventPreservingWalletIdAndInitialAssets() {
    UUID walletId = UUID.randomUUID();
    Set<String> mutableAssets = new LinkedHashSet<String>(Arrays.asList("ttrx", "tusdt", "tbtc"));

    WalletCreatedEvent event = new WalletCreatedEvent(walletId, mutableAssets);

    // Mutacao na colecao original nao deve afetar o evento
    mutableAssets.add("teth");

    assertThat(event.getWalletId()).isEqualTo(walletId);
    assertThat(event.getInitialAssets()).containsExactly("ttrx", "tusdt", "tbtc");
    assertThat(event.getOccurredAt()).isNotNull();
    assertThatThrownBy(() -> event.getInitialAssets().add("teth"))
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void shouldReturnEmptySetWhenInitialAssetsIsNull() {
    UUID walletId = UUID.randomUUID();

    WalletCreatedEvent event = new WalletCreatedEvent(walletId, null);

    assertThat(event.getWalletId()).isEqualTo(walletId);
    assertThat(event.getInitialAssets()).isEmpty();
    assertThat(event.getOccurredAt()).isNotNull();
  }
}
