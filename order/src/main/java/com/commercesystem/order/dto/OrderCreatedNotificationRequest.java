package com.commercesystem.order.dto;


import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class OrderCreatedNotificationRequest {

    private Long orderId;
    private String customerEmail;
    private String customerName;
    private String message;
}
