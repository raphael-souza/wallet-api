package com.example.webhookEvent.handler;

import com.example.webhookEvent.dto.WebhookHandlerResult;
import com.example.webhookEvent.entity.WebhookEvent;

public interface WebhookHandlerInterface {
  String supportedEventType();

  WebhookHandlerResult handle(WebhookEvent event);
}
