package com.example.webhook.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webhook.entity.WebhookEvent;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, UUID> {
}
