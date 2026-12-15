package com.example.wallet.handler;

import com.example.wallet.event.EventHandler;
import com.example.wallet.event.WalletCreatedEvent;
import com.example.wallet.integration.BitgoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SyncWalletBalanceHandler implements EventHandler<WalletCreatedEvent> {
    private static final Logger log = LoggerFactory.getLogger(SyncWalletBalanceHandler.class);
    private final BitgoService bitgoService;

    public SyncWalletBalanceHandler(BitgoService bitgoService) {
        this.bitgoService = bitgoService;
    }

    @Override
    @Async("domainEventsExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(WalletCreatedEvent event) {
        try {
            log.info("Sincronizando Saldo do walletAssetId{} para walletId {}", event.getInitialAssets(), event.getWalletId());
        } catch (Exception ex) {
            log.error("Erro ao sincronizar saldos para WalletId={}", event.getWalletId());
        }
    }
}
