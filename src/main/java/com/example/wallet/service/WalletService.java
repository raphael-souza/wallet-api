package com.example.wallet.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.example.wallet.dto.WalletResponse;

import com.example.wallet.dto.WalletRequest;
import com.example.wallet.entity.Wallet;
import com.example.wallet.repository.WalletRepository;

@Service
public class WalletService {
  private final WalletRepository repository;

  public WalletService(WalletRepository repository) {
    this.repository = repository;
  }

  public WalletResponse create(WalletRequest request) {
    Wallet wallet = new Wallet(
        request.label(),
        request.coin(),
        request.network());

    return toResponse(repository.save(wallet));
  }

  public List<WalletResponse> findAll() {
    return repository.findAll()
        .stream()
        .map(this::toResponse)
        .toList();
  }

  public WalletResponse findById(UUID id) {
    return toResponse(findWallet(id));
  }

  public WalletResponse update(UUID id, WalletRequest request) {
    Wallet wallet = findWallet(id);

    wallet.setLabel(request.label());
    wallet.setCoin(request.coin());
    wallet.setNetwork(request.network());

    return toResponse(repository.save(wallet));
  }

  public void delete(UUID id) {
    Wallet wallet = findWallet(id);
    repository.delete(wallet);
  }

  private Wallet findWallet(UUID id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Wallet not found"));
  }

  private WalletResponse toResponse(Wallet wallet) {
    return new WalletResponse(
        wallet.getId(),
        wallet.getLabel(),
        wallet.getCoin(),
        wallet.getNetwork(),
        wallet.getStatus(),
        wallet.getCreatedAt());
  }
}
