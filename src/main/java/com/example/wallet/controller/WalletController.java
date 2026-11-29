package com.example.wallet.controller;

import com.example.wallet.dto.WalletRequest;
import com.example.wallet.dto.WalletResponse;
import com.example.wallet.service.WalletService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
@RestController 
@RequestMapping("/api/v1/wallets")
public class WalletController {

  private final WalletService service;

  public WalletController(WalletService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<WalletResponse> create(
    @Valid @RequestBody WalletRequest request
  ) {
    return ResponseEntity
      .status(HttpStatus.CREATED)
      .body(service.create(request));
  }

  @GetMapping
  public List<WalletResponse> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public WalletResponse findById(@PathVariable UUID id) {
    return service.findById(id);
  }

  @PutMapping("/{id}")
  public WalletResponse update(
    @PathVariable UUID id,
    @Valid @RequestBody WalletRequest request
  ) {
    return service.update(id, request);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
     
}
