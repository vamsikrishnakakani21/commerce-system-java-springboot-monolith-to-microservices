package com.commercesystem.order.dto;

import java.math.BigDecimal;

public record OrderCreatedPaymentRequest(
        Long orderId,
        BigDecimal amount) {
}
