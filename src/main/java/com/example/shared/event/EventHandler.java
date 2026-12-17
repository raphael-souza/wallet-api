package com.example.shared.event;

public interface EventHandler<T extends DomainEvent>{
    void handle(T event);
}
