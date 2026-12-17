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

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

  @PostMapping("/bitgo")
  public ResponseEntity<Void> receiveBitgoWebhook(@RequestBody Map<String, Object> payload) {
    throw new UnsupportedOperationException("Unimplemented method 'receiveBitgoWebhook'");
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
