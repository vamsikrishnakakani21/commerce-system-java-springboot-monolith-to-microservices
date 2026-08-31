package com.commercesystem.order.client.payment;

import com.commercesystem.order.dto.OrderCreatedPaymentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResilientPaymentClient implements PaymentClient {

    private final FeignPaymentClient feignPaymentClient;

    @Override
    @CircuitBreaker(name="payment", fallbackMethod = "paymentFallback")
    public Long processPayment(OrderCreatedPaymentRequest request) {
        log.info("Post request to Payment {} via FeignClient", request);
        return feignPaymentClient.processPayment(request);
    }

    public Long paymentFallback(OrderCreatedPaymentRequest request, Exception ex) {
        log.error("Payment Service unavailable. FeignClient skipped payment. OrderId={} with amount={}",
                request.orderId(), request.amount(), ex);
        return 0L;
    }
}
