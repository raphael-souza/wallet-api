package com.example.wallet.usecase;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.example.wallet.config.WalletProperties;
import com.example.wallet.dto.WalletRequest;
import com.example.wallet.dto.WalletResponse;
import com.example.wallet.entity.Wallet;
import com.example.wallet.event.WalletCreatedEvent;
import com.example.wallet.integration.bitgo.BitgoService;
import com.example.wallet.repository.WalletRepository;

import jakarta.transaction.Transactional;

@Service
public class CreateWalletUsecase {

  private final WalletRepository walletRepository;
  private final BitgoService bitgoService;
  private final WalletProperties walletProperties;
  private final ApplicationEventPublisher eventPublisher;

  public CreateWalletUsecase(
      WalletRepository walletRepository,
      BitgoService bitgoService,
      WalletProperties walletProperties,
      ApplicationEventPublisher eventPublisher) {
    this.walletRepository = walletRepository;
    this.bitgoService = bitgoService;
    this.walletProperties = walletProperties;
    this.eventPublisher = eventPublisher;
  }

  @Transactional
  public WalletResponse execute(WalletRequest request) {
    Map<String, Object> bitgoResponse = bitgoService.createMpcWallet(
        request.label(),
        request.coin());

    Map<String, Object> walletData = extractWalletMap(bitgoResponse);

    Wallet wallet = new Wallet(request.label(), request.coin(), request.network());
    wallet.setBitgoWalletId(getStringOrDefault(walletData, "id", ""));
    wallet.setReceiveAddress(getStringOrDefault(walletData, "receiveAddress", ""));
    wallet.setType(getStringOrDefault(walletData, "type", "hot"));
    wallet.setRole(getStringOrDefault(walletData, "role", "admin"));
    wallet.setPayload(bitgoResponse);

    Set<String> assets = new LinkedHashSet<String>(walletProperties.getDefaultAssets());

    for (String token : assets) {
      wallet.addWalletAsset(token);
    }

    // TODO antes deve gerar eventos para criar carteira bitgo, webhooks e
    // whitelist.
    // aqui também armazenar de forma segura as chaves publicas de bkp
    // verificar se é necessario usar um passphrase UNICO por user para gerar a
    // carteira bitgo, caso sim,
    // armazenar de forma segura.
    Wallet saved = walletRepository.save(wallet);

    eventPublisher.publishEvent(new WalletCreatedEvent(saved.getId(), assets));

    return new WalletResponse(
        saved.getId(),
        saved.getLabel(),
        saved.getCoin(),
        saved.getNetwork(),
        saved.getStatus(),
        saved.getCreatedAt());
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> extractWalletMap(Map<String, Object> bitgoResponse) {
    if (bitgoResponse != null && bitgoResponse.get("wallet") instanceof Map) {
      return (Map<String, Object>) bitgoResponse.get("wallet");
    }
    return bitgoResponse;
  }

  private String getStringOrDefault(Map<String, Object> map, String key, String defaultValue) {
    if (map == null) {
      return defaultValue;
    }
    Object value = map.get(key);
    return value != null ? String.valueOf(value) : defaultValue;
  }
}
