package com.commercesystem.order.service;

import com.commercesystem.common.exception.ResourceNotFoundException;
import com.commercesystem.order.client.notification.NotificationClient;
import com.commercesystem.order.client.payment.PaymentClient;
import com.commercesystem.order.dto.CreateOrderRequest;
import com.commercesystem.order.dto.CreateOrderResponse;
import com.commercesystem.order.dto.OrderCreatedPaymentRequest;
import com.commercesystem.order.entity.Order;
import com.commercesystem.order.entity.OrderStatus;
import com.commercesystem.order.entity.OutboxEvent;
import com.commercesystem.order.entity.OutboxStatus;
import com.commercesystem.order.event.OrderCreatedEvent;
import com.commercesystem.order.kafka.OrderEventProducer;
import com.commercesystem.order.repository.OrderRepository;
import com.commercesystem.order.repository.OutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderServiceImpl
        implements OrderService {

    private final OrderRepository orderRepository;

    private final OutboxRepository outboxRepository;

    private final PaymentClient paymentClient;

    private final NotificationClient notificationClient;

    private final ApplicationEventPublisher eventPublisher;

    private final OrderEventProducer orderEventProducer;

    private final ObjectMapper objectMapper;

    @Override
    public CreateOrderResponse createOrder(
            CreateOrderRequest request) {

        log.info("Creating Order...");

        Order order =
                Order.builder()
                        .productName(request.productName())
                        .quantity(request.quantity())
                        .amount(request.amount())
                        .status(OrderStatus.CREATED)
                        .build();

        orderRepository.save(order);

        log.info("Payment Processing...");

        OrderCreatedPaymentRequest orderCreatedPaymentRequest = new OrderCreatedPaymentRequest(order.getId(), request.amount());

        Long paymentId = paymentClient.processPayment(orderCreatedPaymentRequest);

        order.setPaymentId(paymentId);
        order.setStatus(OrderStatus.PAYMENT_COMPLETED);

//      orderRepository.save(order);

//        log.info("Sending Notification...");
//
//        try {
//
//        OrderCreatedNotificationRequest orderCreatedNotificationRequest = OrderCreatedNotificationRequest.builder()
//                .eventID(UUID.randomUUID())
//                .orderId(order.getId())
//                .customerEmail("customer1@company.com")
//                .customerName("Customer1")
//                .message("Order " + order.getId() + " Created Successfully")
//                .build();

//        notificationClient.sendNotification(orderCreatedNotificationRequest);
//
//            log.info("Notification Sent successfully for OrderId: {}", order.getId());
//        } catch (Exception e) {
//            log.info("Notification failed for OrderId: {}", order.getId());
//        }

//        log.info("Publishing OrderCreation event");
//        eventPublisher.publishEvent(
//                new OrderCreatedEvent(
//                        order.getId(),
//                        "Order created successfully"
//                )
//        );

        log.info("Saving OrderCreated OutboxEvent ...");
        OrderCreatedEvent event =
                new OrderCreatedEvent(
                        UUID.randomUUID(),
                        Instant.now(),
                        order.getId(),
                        1L, // order.getCustomerId(),
                        "Customer1",
                        "customer1@company.com",
                        order.getAmount(),
                        order.getStatus().name()
                );

//        orderEventProducer.publish(event);

        String payload = null;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

        OutboxEvent outboxEvent =
                OutboxEvent.builder()
                        .aggregateType("ORDER")
                        .aggregateId(order.getId())
                        .eventType("ORDER_CREATED")
                        .payload(payload)
                        .status(OutboxStatus.NEW)
                        .retryCount(0)
                        .lastError("")
                        .createdAt(LocalDateTime.now())
                        .build();

        outboxRepository.save(outboxEvent);

        log.info("Order Response Returning...");

        return new CreateOrderResponse(
                order.getId(),
                paymentId,
                order.getStatus().name()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CreateOrderResponse getOrderById(Long orderId) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Order not found with id: " + orderId));

        return new CreateOrderResponse(
                order.getId(),
                order.getPaymentId(),
                order.getStatus().name()
        );
    }

}
