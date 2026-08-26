package com.commercesystem.order.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(

        UUID eventId,

        Instant occurredAt,

        Long orderId,

        Long customerId,

        String customerName,

        String customerEmail,

        BigDecimal amount,

        String status
) {
}
