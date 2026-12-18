package com.example.wallet.handler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import com.example.wallet.config.AsyncEventsConfig;
import com.example.wallet.config.WalletProperties;
import com.example.wallet.entity.Wallet;
import com.example.wallet.event.WalletCreatedEvent;
import com.example.wallet.integration.bitgo.BitgoService;
import com.example.wallet.repository.WalletRepository;

@SpringJUnitConfig(classes = {
    AsyncEventsConfig.class,
    ProvisionWalletWebhooksHandler.class,
    SyncWalletBalanceHandler.class,
    WalletCreatedEventHandlersTest.TestTransactionConfig.class
})
class WalletCreatedEventHandlersTest {

  @Configuration
  @EnableTransactionManagement(proxyTargetClass = true)
  static class TestTransactionConfig {

    @Bean
    PlatformTransactionManager transactionManager() {
      return new AbstractPlatformTransactionManager() {
        private static final long serialVersionUID = 1L;

        @Override
        protected Object doGetTransaction() {
          return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
        }
      };
    }

    @Bean
    TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
      return new TransactionTemplate(transactionManager);
    }
  }

  @Autowired
  private ApplicationEventPublisher eventPublisher;

  @Autowired
  private TransactionTemplate transactionTemplate;

  @MockitoBean
  private BitgoService bitgoService;

  @MockitoBean
  private WalletRepository walletRepository;

  @MockitoBean
  private WalletProperties walletProperties;

  @MockitoSpyBean
  private ProvisionWalletWebhooksHandler provisionWalletWebhooksHandler;

  @MockitoSpyBean
  private SyncWalletBalanceHandler syncWalletBalanceHandler;

  @Test
  void shouldInvokeHandlersOnlyAfterTransactionCommit() {
    UUID walletId = UUID.randomUUID();
    Wallet wallet = new Wallet("Main Wallet", "ttrx", "testnet");
    wallet.setBitgoWalletId("bitgo-wallet-123");
    when(this.walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));
    when(this.walletProperties.getInitialWebhooks())
        .thenReturn(Arrays.asList("transfer", "pendingapproval"));

    Set<String> assets = new LinkedHashSet<String>(Arrays.asList("ttrx", "tusdt", "tbtc"));
    final WalletCreatedEvent event = new WalletCreatedEvent(walletId, assets);

    this.transactionTemplate.execute(new TransactionCallbackWithoutResult() {
      @Override
      protected void doInTransactionWithoutResult(TransactionStatus status) {
        eventPublisher.publishEvent(event);

        // Antes do commit, nenhum handler AFTER_COMMIT deve ter sido chamado
        verify(provisionWalletWebhooksHandler, never()).handle(any(WalletCreatedEvent.class));
        verify(syncWalletBalanceHandler, never()).handle(any(WalletCreatedEvent.class));
      }
    });

    // Apos o commit, ambos os handlers sao executados assincronamente
    verify(this.provisionWalletWebhooksHandler, timeout(2000).times(1)).handle(event);
    verify(this.syncWalletBalanceHandler, timeout(2000).times(1)).handle(event);
    verify(this.bitgoService, timeout(2000).times(1))
        .createWebhookToWallet("bitgo-wallet-123", "ttrx", "transfer");
    verify(this.bitgoService, timeout(2000).times(1))
        .createWebhookToWallet("bitgo-wallet-123", "ttrx", "pendingapproval");
    verify(this.bitgoService, timeout(2000).times(1))
        .syncWalletBalance("bitgo-wallet-123", "ttrx");
  }

  @Test
  void shouldNotInvokeHandlersWhenTransactionRollsBack() {
    UUID walletId = UUID.randomUUID();
    Set<String> assets = new LinkedHashSet<String>(Arrays.asList("ttrx", "tusdt", "tbtc"));
    final WalletCreatedEvent event = new WalletCreatedEvent(walletId, assets);

    this.transactionTemplate.execute(new TransactionCallbackWithoutResult() {
      @Override
      protected void doInTransactionWithoutResult(TransactionStatus status) {
        eventPublisher.publishEvent(event);
        status.setRollbackOnly();
      }
    });

    verify(this.provisionWalletWebhooksHandler, after(300).never()).handle(any(WalletCreatedEvent.class));
    verify(this.syncWalletBalanceHandler, after(300).never()).handle(any(WalletCreatedEvent.class));
  }
}
