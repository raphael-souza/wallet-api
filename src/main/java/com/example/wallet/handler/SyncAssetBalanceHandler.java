package com.example.wallet.handler;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.shared.event.EventHandler;
import com.example.wallet.entity.Wallet;
import com.example.wallet.event.WalletCreatedEvent;
import com.example.wallet.integration.bitgo.BitgoService;
import com.example.wallet.repository.WalletRepository;

// Atualiza o valor disponível na Bitgo com o saldo da
// plataforma. buscar esse valor para todos ativos da wallet
@Component
public class SyncAssetBalanceHandler implements EventHandler<WalletCreatedEvent> {

  private static final Logger log = LoggerFactory.getLogger(SyncAssetBalanceHandler.class);
  private final WalletRepository walletRepository;
  private final BitgoService bitgoService;

  public SyncAssetBalanceHandler(WalletRepository walletRepository, BitgoService bitgoService) {
    this.walletRepository = walletRepository;
    this.bitgoService = bitgoService;
  }

  @Override
  @Async("domainEventsExecutor")
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handle(WalletCreatedEvent event) {
    try {
      log.info("Syncing asset balance for wallet: {}", event.getWalletId());
      Wallet wallet = this.walletRepository.findById(event.getWalletId())
          .orElseThrow(() -> new IllegalStateException("Wallet not found: " + event.getWalletId()));

      // TODO: substituir por metodo especifico de sync por ativo quando implementado
      // no BitgoService
      this.bitgoService.syncWalletBalance(wallet.getBitgoWalletId(), wallet.getCoin());
    } catch (Exception e) {
      log.error("Error while syncing asset balance for wallet: {}", event.getWalletId(), e);
    }
  }
}
