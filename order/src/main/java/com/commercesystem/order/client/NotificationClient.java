package com.commercesystem.order.client;

import com.commercesystem.order.dto.OrderCreatedNotificationRequest;

public interface NotificationClient {
    void sendNotification(OrderCreatedNotificationRequest notificationRequest);
}
