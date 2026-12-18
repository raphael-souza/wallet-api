package com.example.webhookEvent;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.webhookEvent.dto.WebhookHandlerResult;
import com.example.webhookEvent.entity.WebhookEvent;
import com.example.webhookEvent.handler.WebhookHandlerInterface;
import com.example.webhookEvent.repository.WebhookEventRepository;

@Service
public class WebHookDispatcherService {

  private final Map<String, WebhookHandlerInterface> handlers = new HashMap<String, WebhookHandlerInterface>();
  private final WebhookEventRepository webhookEventRepository;

  public WebHookDispatcherService(
      // seria mais simples injetar handler por handler aqui e fazer um switch case,
      // mas essa abordagem
      // com injeção de dependencia, garante o princio do OCP (open/closed principal).
      // se aparecer mais 10
      // handlers, aqui não precisa de modificação. e o map funciona dinamicamente.
      List<WebhookHandlerInterface> handlerList,
      WebhookEventRepository webhookEventRepository) {
    this.webhookEventRepository = webhookEventRepository;
    for (WebhookHandlerInterface handler : handlerList) {
      handlers.put(handler.supportedEventType(), handler);
    }
  }

  public WebhookEvent dispatch(WebhookEvent event) {
    WebhookHandlerInterface handler = this.handlers.get(event.getEventType());
    if (handler == null) {
      event.setProcessingStatus("ignored");
      event.setAction("unhandled_event");
      event.setMessage("Nenhum Handler definido para eventType=" + event.getEventType());
      event.setProcessedAt(OffsetDateTime.now());

      return this.webhookEventRepository.save(event);
    }

    try {
      WebhookHandlerResult result = handler.handle(event);
      event.setProcessingStatus(result.isIgnored() ? "ignored" : "processed");
      event.setAction(result.getAction());
      event.setMessage(result.getMessage());
      event.setProcessingResult(result.getData());
    } catch (Exception ex) {
      event.setProcessingStatus("failed");
      event.setErrorMessage(ex.getMessage());
    }

    event.setProcessedAt(OffsetDateTime.now());

    return this.webhookEventRepository.save(event);
  }
}
