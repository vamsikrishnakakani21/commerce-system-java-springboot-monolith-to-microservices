package com.commercesystem.order.client;

import com.commercesystem.order.dto.OrderCreatedNotificationRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestTemplate;

//@Component
@RequiredArgsConstructor
@Slf4j
public class RestTemplateNotificationClient implements NotificationClient{

    private final RestTemplate restTemplate;

    @Value("${notification.base-url}")
    private String baseUrl;

    @Override
    @CircuitBreaker(
            name = "notification",
            fallbackMethod = "notificationFallback"
    )
    public void sendNotification(OrderCreatedNotificationRequest notificationRequest) {

        log.info("Post request to Notification via RestTemplate");
        restTemplate.postForLocation(
                baseUrl+"/api/notifications/order-created",
                notificationRequest
        );
    }

    public void notificationFallback(
            OrderCreatedNotificationRequest request,
            Exception ex) {

        log.error("Notification Service unavailable. RestTemplate skipped Notification. OrderId={}",
                request.getOrderId(), ex);

        // Later:
        // Kafka
        // Database table
        // Retry queue
    }
}
