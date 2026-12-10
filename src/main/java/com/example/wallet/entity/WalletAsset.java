package com.example.wallet.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "wallet_assets")
public class WalletAsset {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "wallet_id", nullable = false)
  private Wallet wallet;

  @Column(name = "token", nullable = false, length = 20)
  private String token;

  @Column(nullable = false, precision = 36, scale = 18)
  private BigDecimal balance;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  protected WalletAsset() {

  }

  public WalletAsset(Wallet wallet, String token, BigDecimal balance) {
    this.wallet = wallet;
    this.token = token;
    this.balance = balance;
  }

  @PrePersist
  protected void onCreate() {
    this.createdAt = LocalDateTime.now();
  }

  public UUID getId() {
    return id;
  }

  public Wallet getWallet() {
    return wallet;
  }

  public String getToken() {
    return token;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setBalance(BigDecimal balance) {
    this.balance = balance;
  }

  public void setWallet(Wallet wallet) {
    this.wallet = wallet;
  }

  public void setToken(String token) {
    this.token = token;
  }

}
