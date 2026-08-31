package com.commercesystem.order.client.notification;

import com.commercesystem.order.dto.OrderCreatedNotificationRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@Primary
public class ResilientNotificationClient implements NotificationClient {

    private final FeignNotificationClient feignClient;

    @Override
    @CircuitBreaker(
            name = "notification",
            fallbackMethod = "notificationFallback"
    )
    public void sendNotification(OrderCreatedNotificationRequest request) {
        log.info("Post request to Notification {} via FeignClient", request);
        feignClient.sendNotification(request);
    }

    public void notificationFallback(
            OrderCreatedNotificationRequest request,
            Exception ex) {

        log.error("Notification Service unavailable. FeignClient skipped Notification. OrderId={}",
                request.getOrderId(), ex);
    }
}
