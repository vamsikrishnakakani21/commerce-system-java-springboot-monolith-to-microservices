package com.commercesystem.order.scheduler;

import com.commercesystem.order.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private final OutboxService outboxService;

    @Scheduled(fixedDelay = 10000)
    public void publishPendingEvents() {

        log.info("Checking for pending Outbox events");

        // outboxService.publishPendingEvents();

        boolean process = true;

        while (process) {
            process = outboxService.processBatch();
        }

        log.info("Processed pending Outbox events");

    }

}
