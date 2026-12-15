package com.example.wallet.handler;

import com.example.wallet.event.EventHandler;
import com.example.wallet.event.WalletCreatedEvent;
import com.example.wallet.integration.BitgoService;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ProvisionWalletWebhooksHandler implements EventHandler<WalletCreatedEvent> {

    private static final Logger log = LoggerFactory.getLogger(ProvisionWalletWebhooksHandler.class);
    private final BitgoService bitgoService;

    public ProvisionWalletWebhooksHandler(BitgoService bitgoService) {
        this.bitgoService = bitgoService;
    }

    @Override
    @Async("domainEventsExecutor")
    @TransactionalEventListener(phase= TransactionPhase.AFTER_COMMIT)
    public void handle(WalletCreatedEvent event) {
        try {
            log.info("Iniciando criacao de webhooks");
            // Exemplo: bitgoService.registerDefaultWebhooks(event.getWalletId(), event.getInitialAssets());
        } catch (Exception ex) {
            log.error("Erro ao criar webhooks para walletId={}", event.getWalletId(), ex);
        }
    }
}
