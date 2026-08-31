package com.commercesystem.order.client.payment;

import com.commercesystem.order.dto.OrderCreatedPaymentRequest;

public interface PaymentClient {

    Long processPayment(OrderCreatedPaymentRequest request);
}
