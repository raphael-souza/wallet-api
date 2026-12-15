package com.example.wallet.event;

public interface EventHandler<T extends DomainEvent>{
    void handle(T event);
}
