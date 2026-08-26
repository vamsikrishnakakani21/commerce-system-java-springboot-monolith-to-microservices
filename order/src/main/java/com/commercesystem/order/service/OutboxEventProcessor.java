package com.commercesystem.order.service;

import com.commercesystem.order.entity.OutboxEvent;
import com.commercesystem.order.entity.OutboxStatus;
import com.commercesystem.order.event.OrderCreatedEvent;
import com.commercesystem.order.kafka.OrderEventProducer;
import com.commercesystem.order.repository.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxEventProcessor {

    private static final int MAX_RETRIES = 5;

    private final OutboxRepository outboxRepository;

    private final OrderEventProducer orderEventProducer;

    private final ObjectMapper objectMapper;

//    @Transactional
    public void publishOne(OutboxEvent event) {

        try {

            OrderCreatedEvent orderEvent =
                    objectMapper.readValue(
                            event.getPayload(),
                            OrderCreatedEvent.class
                    );

            orderEventProducer
                    .publish(orderEvent)
                    .get();

            event.setStatus(OutboxStatus.PUBLISHED);

            event.setPublishedAt(LocalDateTime.now());

            event.setNextRetryAt(null);

            event.setLastError(null);

            outboxRepository.save(event);

            log.info(
                    "OutboxEvent {} for {} Id: {} published successfully",
                    event.getId(), event.getEventType(), event.getAggregateId()
            );

        } catch (Exception ex) {

            handleFailure(event, ex);

        }
    }

    private void handleFailure(OutboxEvent event, Exception ex) {

        int retryCount = event.getRetryCount() + 1;

        event.setRetryCount(retryCount);

        event.setLastError(ex.getMessage());

        if (retryCount >= MAX_RETRIES) {

            event.setStatus(OutboxStatus.FAILED);

            event.setNextRetryAt(null);

            log.error(
                    "Outbox event {} permanently failed after {} attempts",
                    event.getId(),
                    retryCount,
                    ex
            );

        } else {

            event.setStatus(OutboxStatus.NEW);

            event.setNextRetryAt(calculateNextRetryTime(retryCount));

            log.warn(
                    "Outbox event {} failed. Retry {} scheduled at {}",
                    event.getId(),
                    retryCount,
                    event.getNextRetryAt()
            );
        }

        outboxRepository.save(event);

    }

    private LocalDateTime calculateNextRetryTime(int retryCount) {

        long delaySeconds = 5L * (1L << (retryCount - 1));

        return LocalDateTime.now()
                .plusSeconds(delaySeconds);
    }

}
