package com.example.wallet.reposytory;

import com.example.wallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface WalletRepository
    extends JpaRepository<Wallet, UUID> {
}
