package com.commercesystem.order.client.notification;

import com.commercesystem.order.dto.OrderCreatedNotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "notification-service"
)
public interface FeignNotificationClient {

    @PostMapping("/api/notifications/order-created")
    void sendNotification(@RequestBody OrderCreatedNotificationRequest request);

}
