package com.example.webhookEvent.handler;

import com.example.shared.event.EventHandler;
import com.example.webhookEvent.event.TransferCompleted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LowFeeBalanceHandler implements EventHandler<TransferCompleted> {

  private static final Logger log = LoggerFactory.getLogger(LowFeeBalanceHandler.class);

  @Override
  @Async("domainEventsExecutor")
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handle(TransferCompleted event) {
    log.info("Processando evento TransferCompleted para walletId={} transferId={}",
        event.getWalletId(), event.getTransferId());
    // TODO: implementar acao de low fee balance e atualizar WebhookEvent/Wallet
  }
}
