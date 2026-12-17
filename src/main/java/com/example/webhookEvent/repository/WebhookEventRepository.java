package com.example.webhookEvent.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webhookEvent.entity.WebhookEvent;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, UUID> {
}
