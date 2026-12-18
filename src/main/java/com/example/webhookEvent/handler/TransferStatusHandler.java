package com.example.webhookEvent.handler;

import org.springframework.stereotype.Component;

import com.example.webhookEvent.dto.WebhookHandlerResult;
import com.example.webhookEvent.entity.WebhookEvent;

@Component
public class TransferStatusHandler implements WebhookHandlerInterface {

  @Override
  public String supportedEventType() {
    return "transfer_status";
  }

  @Override
  public WebhookHandlerResult handle(WebhookEvent event) {

    return WebhookHandlerResult.handled("transfer_status", "Transfer status event handled successfully", null);
  }

}