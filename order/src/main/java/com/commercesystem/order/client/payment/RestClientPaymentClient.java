package com.commercesystem.order.client.payment;

import com.commercesystem.order.dto.OrderCreatedPaymentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
@Primary
public class RestClientPaymentClient implements PaymentClient{

    private final RestClient restClient;

    @Value("${payment.base-url}")
    private String paymentServiceUrl;

    @Override
    @CircuitBreaker(name="payment", fallbackMethod = "paymentFallback")
    public Long processPayment(OrderCreatedPaymentRequest request) {
        log.info("Post request to Payment {} via RestClient", request);
        return restClient.post()
                .uri(paymentServiceUrl + "/api/payments/order-created")
                .body(request)
                .retrieve()
                .body(Long.class);
    }

    public Long paymentFallback(OrderCreatedPaymentRequest request, Exception ex) {
        log.error("Payment Service unavailable. RestClient skipped payment. OrderId={} with amount={}",
                request.orderId(), request.amount(), ex);
        return 0L;
    }
}
