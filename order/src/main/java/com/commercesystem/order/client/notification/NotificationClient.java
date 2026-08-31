package com.commercesystem.order.client.notification;

import com.commercesystem.order.dto.OrderCreatedNotificationRequest;

public interface NotificationClient {
    void sendNotification(OrderCreatedNotificationRequest request);
}
