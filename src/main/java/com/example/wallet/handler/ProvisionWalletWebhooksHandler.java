package com.example.wallet.handler;

import com.example.shared.event.EventHandler;
import com.example.wallet.config.WalletProperties;
import com.example.wallet.entity.Wallet;
import com.example.wallet.event.WalletCreatedEvent;
import com.example.wallet.integration.bitgo.BitgoService;
import com.example.wallet.repository.WalletRepository;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// na pratica, pensando em um pub/sub esse carinha é o consumer. quem gera o evendo na criação da carteira
// é o publisher que gera um objeto do tipo WalletCreatedEvent. aqui ele é processado somente após salvar
//  a wallet no banco como um after_comit
@Component
public class ProvisionWalletWebhooksHandler implements EventHandler<WalletCreatedEvent> {

  private static final Logger log = LoggerFactory.getLogger(ProvisionWalletWebhooksHandler.class);
  private final WalletRepository walletRepository;
  private final BitgoService bitgoService;
  private final WalletProperties walletProperties;

  public ProvisionWalletWebhooksHandler(
      WalletRepository walletRepository,
      BitgoService bitgoService,
      WalletProperties walletProperties) {
    this.walletRepository = walletRepository;
    this.bitgoService = bitgoService;
    this.walletProperties = walletProperties;
  }

  @Override
  @Async("domainEventsExecutor")
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handle(WalletCreatedEvent event) {
    try {
      log.info("Iniciando criacao de webhooks para walletId={}", event.getWalletId());
      Wallet wallet = this.walletRepository.findById(event.getWalletId())
          .orElseThrow(() -> new IllegalStateException("Wallet not found: " + event.getWalletId()));

      for (String webhookStr : walletProperties.getInitialWebhooks()) {
        this.bitgoService.createWebhookToWallet(wallet.getBitgoWalletId(), wallet.getCoin(), webhookStr);
      }

      // TODO: refletir resultado na wallet e persistir via
      // walletRepository.save(wallet)
    } catch (Exception ex) {
      log.error("Erro ao criar webhooks para walletId={}", event.getWalletId(), ex);
    }
  }
}
