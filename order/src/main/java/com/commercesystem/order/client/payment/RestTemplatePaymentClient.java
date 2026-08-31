package com.commercesystem.order.client.payment;

import com.commercesystem.order.dto.OrderCreatedPaymentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestTemplatePaymentClient implements PaymentClient {

    private final RestTemplate restTemplate;

    @Value("${payment.base-url}")
    private String paymentServiceUrl;

    @Override
    @CircuitBreaker(name="payment", fallbackMethod = "paymentFallback")
    public Long processPayment(OrderCreatedPaymentRequest request) {
        log.info("Post request to Payment {} via RestTemplate", request);
        return restTemplate.postForEntity(paymentServiceUrl +"/api/payments/order-created", request, Long.class).getBody();
    }

    public Long paymentFallback(OrderCreatedPaymentRequest request, Exception ex) {
        log.error("Payment Service unavailable. RestTemplate skipped payment. OrderId={} with amount={}",
                request.orderId(), request.amount(), ex);
        return 0L;
    }
}
