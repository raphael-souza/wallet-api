package com.example.wallet.handler;

import com.example.shared.event.EventHandler;
import com.example.wallet.entity.Wallet;
import com.example.wallet.event.WalletCreatedEvent;
import com.example.wallet.integration.bitgo.BitgoService;
import com.example.wallet.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SyncWalletBalanceHandler implements EventHandler<WalletCreatedEvent> {
  private static final Logger log = LoggerFactory.getLogger(SyncWalletBalanceHandler.class);
  private final WalletRepository walletRepository;
  private final BitgoService bitgoService;

  public SyncWalletBalanceHandler(WalletRepository walletRepository, BitgoService bitgoService) {
    this.walletRepository = walletRepository;
    this.bitgoService = bitgoService;
  }

  @Override
  @Async("domainEventsExecutor")
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handle(WalletCreatedEvent event) {
    try {
      log.info("Sincronizando Saldo do walletAssetId{} para walletId {}", event.getInitialAssets(),
          event.getWalletId());
      Wallet wallet = this.walletRepository.findById(event.getWalletId())
          .orElseThrow(() -> new IllegalStateException("Wallet not found: " + event.getWalletId()));

      this.bitgoService.syncWalletBalance(wallet.getBitgoWalletId(), wallet.getCoin());
      // TODO: refletir saldo retornado na wallet/assets e persistir via walletRepository.save(wallet)
    } catch (Exception ex) {
      log.error("Erro ao sincronizar saldos para WalletId={}", event.getWalletId(), ex);
    }
  }
}
