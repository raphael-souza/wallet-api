package com.example.transfer.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.transfer.entity.Transfer;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {
}
