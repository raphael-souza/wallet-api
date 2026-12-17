package com.example.wallet.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.wallet.entity.Wallet;
import com.example.wallet.integration.bitgo.BitgoService;
import com.example.wallet.repository.WalletRepository;
import com.example.wallet.event.EventHandler;
import com.example.wallet.event.WalletCreatedEvent;

@Component
public class InitializeWalletWithEnergyFeeHandler implements EventHandler<WalletCreatedEvent> {

  private static final Logger log = LoggerFactory.getLogger(InitializeWalletWithEnergyFeeHandler.class);
  private final WalletRepository walletRepository;
  private final BitgoService bitgoService;

  public InitializeWalletWithEnergyFeeHandler(WalletRepository walletRepository, BitgoService bitgoService) {
    this.walletRepository = walletRepository;
    this.bitgoService = bitgoService;
  }

  @Override
  @Async("domainEventsExecutor")
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handle(WalletCreatedEvent event) {
    try {
      log.info("Initializing wallet with energy fee for wallet: {}", event.getWalletId());
      Wallet wallet = this.walletRepository.findById(event.getWalletId())
          .orElseThrow(() -> new IllegalStateException("Wallet not found: " + event.getWalletId()));

      this.bitgoService.initializeWalletWithEnergyFee(wallet.getBitgoWalletId(), wallet.getCoin());
      // TODO: refletir resultado na wallet e persistir via walletRepository.save(wallet)
    } catch (Exception e) {
      log.error("Error while initializing wallet with energy fee for wallet: {}", event.getWalletId(), e);
    }
  }
}
