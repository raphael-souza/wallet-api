package com.example.webhookEvent.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.webhookEvent.WebHookDispatcherService;
import com.example.webhookEvent.entity.WebhookEvent;
import com.example.webhookEvent.repository.WebhookEventRepository;

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

  private final WebhookEventRepository webhookEventRepository;
  private final WebHookDispatcherService webhookDispatcherService;

  public WebhookController(
    WebhookEventRepository webhookEventRepository,
    WebHookDispatcherService webhookDispatcherService
  ) {
    this.webhookDispatcherService = webhookDispatcherService;
    this.webhookEventRepository = webhookEventRepository;
  }

  @PostMapping("/bitgo")
  public ResponseEntity<Void> receiveBitgoWebhook(@RequestBody Map<String, Object> payload) {
    String eventId = payload.get("id") != null ? String.valueOf(payload.get("id")) : null;
    String eventType = payload.get("type") != null ? String.valueOf(payload.get("type")) : "UNKNOW";

    if (eventId != null && this.webhookEventRepository.existsByEventId(eventId)) {
      return ResponseEntity.ok().build();
    }

    WebhookEvent event = new WebhookEvent(
      eventType,
      "received",
      "Webhook received",
      payload);
    
    event.setEventId(eventId);

    WebhookEvent saved = this.webhookEventRepository.save(event);
    this.webhookDispatcherService.dispatch(saved);

    return ResponseEntity.ok().build();
  }

  @GetMapping
  public List<Map<String, Object>> findAll() {
    throw new UnsupportedOperationException("Unimplemented method 'findAll'");
  }

  @GetMapping("/{id}")
  public ResponseEntity<Map<String, Object>> findById(@PathVariable UUID id) {
    throw new UnsupportedOperationException("Unimplemented method 'findById'");
  }
}
