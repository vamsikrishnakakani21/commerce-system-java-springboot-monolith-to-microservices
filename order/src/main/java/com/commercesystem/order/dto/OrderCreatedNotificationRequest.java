package com.commercesystem.order.dto;


import lombok.*;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class OrderCreatedNotificationRequest {

    private UUID eventID;
    private Long orderId;
    private String customerEmail;
    private String customerName;
    private String message;
}
