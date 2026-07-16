package com.commercesystem.order.client;

import com.commercesystem.order.dto.OrderCreatedNotificationRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResilientNotificationClient implements NotificationClient {

    private final FeignNotificationClient feignClient;

    @Override
    @CircuitBreaker(
            name = "notification",
            fallbackMethod = "notificationFallback"
    )
    public void sendNotification(OrderCreatedNotificationRequest request) {
        log.info("Post request to Notification via FeignClient");
        feignClient.sendNotification(request);
    }

    public void notificationFallback(
            OrderCreatedNotificationRequest request,
            Exception ex) {

        log.error("Notification Service unavailable. FeignClient skipped Notification. OrderId={}",
                request.getOrderId(), ex);

        // Later:
        // Kafka
        // Database table
        // Retry queue
    }
}