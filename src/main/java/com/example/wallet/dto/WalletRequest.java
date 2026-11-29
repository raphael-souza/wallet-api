package com.example.wallet.dto;

import jakarta.validation.constraints.NotBlank;

public record WalletRequest(

    @NotBlank String label,

    @NotBlank String coin,

    @NotBlank String network
) {}
