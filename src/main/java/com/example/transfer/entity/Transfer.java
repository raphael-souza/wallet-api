package com.example.transfer.entity;

import com.example.wallet.entity.Wallet;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "transfers")
public class Transfer {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "wallet_id", nullable = false)
  private Wallet wallet;

  @Column(nullable = false, length = 50)
  private String status = "pending";

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private LocalDateTime updatedAt;

  @Column(name = "confirmed_at")
  private OffsetDateTime confirmedAt;

  @Column(name = "source_wallet_id", nullable = false)
  private UUID sourceWalletId;

  @Column(name = "destination_wallet_id")
  private UUID destinationWalletId;

  @Column(name = "destination_address", nullable = false, length = 255)
  private String destinationAddress;

  @Column(nullable = false, length = 50)
  private String coin = "ttrx";

  @Column(nullable = false, length = 20)
  private String network = "test";

  @Column(nullable = false, precision = 36, scale = 18)
  private BigDecimal amount;

  @Column(name = "bitgo_transfer_id", nullable = false, length = 255)
  private String bitgoTransferId;

  protected Transfer() {
  }

  public Transfer(
      Wallet wallet,
      UUID sourceWalletId,
      String destinationAddress,
      BigDecimal amount,
      String bitgoTransferId) {
    this.wallet = wallet;
    this.sourceWalletId = sourceWalletId;
    this.destinationAddress = destinationAddress;
    this.amount = amount;
    this.bitgoTransferId = bitgoTransferId;
  }

  @PrePersist
  protected void onCreate() {
    LocalDateTime now = LocalDateTime.now();
    this.createdAt = now;
    this.updatedAt = now;
    if (this.status == null) {
      this.status = "pending";
    }
    if (this.coin == null) {
      this.coin = "ttrx";
    }
    if (this.network == null) {
      this.network = "test";
    }
  }

  @PreUpdate
  protected void onUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public UUID getId() {
    return id;
  }

  public Wallet getWallet() {
    return wallet;
  }

  public void setWallet(Wallet wallet) {
    this.wallet = wallet;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public OffsetDateTime getConfirmedAt() {
    return confirmedAt;
  }

  public void setConfirmedAt(OffsetDateTime confirmedAt) {
    this.confirmedAt = confirmedAt;
  }

  public UUID getSourceWalletId() {
    return sourceWalletId;
  }

  public void setSourceWalletId(UUID sourceWalletId) {
    this.sourceWalletId = sourceWalletId;
  }

  public UUID getDestinationWalletId() {
    return destinationWalletId;
  }

  public void setDestinationWalletId(UUID destinationWalletId) {
    this.destinationWalletId = destinationWalletId;
  }

  public String getDestinationAddress() {
    return destinationAddress;
  }

  public void setDestinationAddress(String destinationAddress) {
    this.destinationAddress = destinationAddress;
  }

  public String getCoin() {
    return coin;
  }

  public void setCoin(String coin) {
    this.coin = coin;
  }

  public String getNetwork() {
    return network;
  }

  public void setNetwork(String network) {
    this.network = network;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public String getBitgoTransferId() {
    return bitgoTransferId;
  }

  public void setBitgoTransferId(String bitgoTransferId) {
    this.bitgoTransferId = bitgoTransferId;
  }
}
