package com.example.webhookEvent.dto;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;

public final class WebhookHandlerResult {

  private final boolean handled;
  private final boolean ignored;
  private final String action;
  private final String message;
  private final Map<String, Object> data;

  public WebhookHandlerResult(
      boolean handled, boolean ignored, String action, String message, Map<String, Object> data) {
    this.handled = handled;
    this.ignored = ignored;
    this.action = action;
    this.message = message;
    this.data = data;
  }

  public static WebhookHandlerResult handled(String action, String message, Map<String, Object> data) {
    return new WebhookHandlerResult(true, false, action, message, data);
  }

  public static WebhookHandlerResult ignored(String action, String message, Map<String, Object> data) {
    return new WebhookHandlerResult(false, true, action, message, data);
  }

  public boolean isHandled() {
    return handled;
  }

  public boolean isIgnored() {
    return ignored;
  }

  public String getAction() {
    return action;
  }

  public String getMessage() {
    return message;
  }

  public Map<String, Object> getData() {
    return data;
  }
}