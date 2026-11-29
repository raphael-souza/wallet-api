package com.example.wallet.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record WalletResponse(
    UUID id,
    String label,
    String coin,
    String network,
    String status,
    LocalDateTime createdAt
) {}
