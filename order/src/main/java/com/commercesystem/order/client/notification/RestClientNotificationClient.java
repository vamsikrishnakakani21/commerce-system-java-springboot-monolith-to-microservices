package com.commercesystem.order.client.notification;

import com.commercesystem.order.dto.OrderCreatedNotificationRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestClientNotificationClient implements NotificationClient{

    private final RestClient restClient;

    @Value("${notification.base-url}")
    private String notificationServiceUrl;

    @Override
    @CircuitBreaker(
            name = "notification",
            fallbackMethod = "notificationFallback"
    )
    public void sendNotification(OrderCreatedNotificationRequest request) {

        log.info("Post request to Notification {} via RestClient", request);

        restClient.post()
                .uri(notificationServiceUrl +"/api/notifications/order-created")
                .body(request)
                .retrieve()
                .toBodilessEntity();

    }

    public void notificationFallback(
            OrderCreatedNotificationRequest request,
            Exception ex) {

        log.error("Notification Service unavailable. RestClient skipped Notification. OrderId={}",
                request.getOrderId(), ex);
    }
}
