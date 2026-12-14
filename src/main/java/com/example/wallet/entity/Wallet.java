package com.example.wallet.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private String coin;

    @Column(nullable = false)
    private String network;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String bitgoWalletId;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String role;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> payload;

    @Column(nullable = false)
    private String receiveAddress;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "wallet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WalletAsset> walletAssets = new ArrayList<WalletAsset>();

    protected Wallet() {

    }

    public Wallet(String label, String coin, String network) {
        this.label = label;
        this.coin = coin;
        this.network = network;
        this.status = "created";
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public String getBitgoWalletId() {
        return bitgoWalletId;
    }

    public void setBitgoWalletId(String bitgoWalletId) {
        this.bitgoWalletId = bitgoWalletId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getReceiveAddress() {
        return receiveAddress;
    }

    public void setReceiveAddress(String receiveAddress) {
        this.receiveAddress = receiveAddress;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<WalletAsset> getWalletAssets() {
        return walletAssets;
    }

    public void addWalletAsset(String token) {
        if (token == null || token.trim().isEmpty()) {
            return;
        }
        String normalizedToken = token.trim();
        for (WalletAsset existing : this.walletAssets) {
            if (normalizedToken.equalsIgnoreCase(existing.getToken())) {
                return;
            }
        }
        this.walletAssets.add(new WalletAsset(this, normalizedToken, BigDecimal.ZERO));
    }
}
