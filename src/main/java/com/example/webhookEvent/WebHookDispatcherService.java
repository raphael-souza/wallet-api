package com.example.webhookEvent;

import com.example.webhookEvent.entity.WebhookEvent;
import com.example.webhookEvent.handler.LowFeeBalanceHandler;
import com.example.webhookEvent.handler.PendingApprovalHandler;
import com.example.webhookEvent.handler.TransferStatusHandler;
import com.example.webhookEvent.handler.TxRequestHandler;

public class WebHookDispatcherService {

  private final LowFeeBalanceHandler lowFeeBalanceHandler;
  private final PendingApprovalHandler pendingApprovalHandler;
  private final TransferStatusHandler transferStatusHandler;
  private final TxRequestHandler txRequestHandler;

  public WebHookDispatcherService(
      LowFeeBalanceHandler lowFeeBalanceHandler,
      PendingApprovalHandler pendingApprovalHandler,
      TransferStatusHandler transferStatusHandler,
      TxRequestHandler txRequestHandler) {
    this.lowFeeBalanceHandler = lowFeeBalanceHandler;
    this.pendingApprovalHandler = pendingApprovalHandler;
    this.transferStatusHandler = transferStatusHandler;
    this.txRequestHandler = txRequestHandler;
  }

  public void dispatch(WebhookEvent payloadEvent) {
    switch (payloadEvent.getEventType()) {
      case "LOW_FEE_BALANCE":
        lowFeeBalanceHandler.handle(payloadEvent);
        break;
      case "PENDING_APPROVAL":
        pendingApprovalHandler.handle(payloadEvent);
        break;
      case "TRANSFER_STATUS":
        transferStatusHandler.handle(payloadEvent);
        break;
      case "TX_REQUEST":
        txRequestHandler.handle(payloadEvent);
        break;
      default:
        throw new IllegalArgumentException("Unknown event type: " + payloadEvent.getEventType());
    }
  }
}
