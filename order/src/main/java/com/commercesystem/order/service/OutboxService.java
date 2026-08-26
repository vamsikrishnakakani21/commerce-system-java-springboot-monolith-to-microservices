package com.commercesystem.order.service;

public interface OutboxService {

    void publishPendingEvents();

    boolean processBatch();
}
