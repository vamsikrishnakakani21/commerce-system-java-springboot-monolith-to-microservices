package com.commercesystem.order.client.payment;

import com.commercesystem.order.dto.OrderCreatedPaymentRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="payment-service")
public interface FeignPaymentClient {

    @PostMapping("/api/payments/order-created")
    public Long processPayment(@RequestBody OrderCreatedPaymentRequest request);

}
