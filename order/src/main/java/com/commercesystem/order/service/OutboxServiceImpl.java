package com.commercesystem.order.service;

import com.commercesystem.order.entity.OutboxEvent;
import com.commercesystem.order.entity.OutboxStatus;
import com.commercesystem.order.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxServiceImpl implements OutboxService {

    private static final int BATCH_SIZE = 2;

    private final OutboxRepository outboxRepository;

    private final OutboxEventProcessor outboxEventProcessor;

    @Value("${server.port}")
    private String serverPort;

    @Override
    public void publishPendingEvents() {

        int page = 0;

        int batchSize = 100;

        Page<OutboxEvent> events;

        do {

            Pageable pageable =
                    PageRequest.of(
                            page,
                            batchSize,
                            Sort.by("id").ascending()
                    );

            events = outboxRepository.findEligibleEvents(
                    OutboxStatus.NEW,
                    LocalDateTime.now(),
                    pageable
            );

            for (OutboxEvent event : events.getContent()) {

                try {

                    log.info(
                            "Instance {} picked OutboxEvent {}",
                            serverPort,
                            event.getId()
                    );

                    outboxEventProcessor.publishOne(event);

                } catch (Exception ex) {

                    log.error(
                            "Failed to publish OutboxEvent {}",
                            event.getId(),
                            ex
                    );
                }
            }

            page++;

        } while (events.hasNext());
    }

    @Transactional
    @Override
    public boolean processBatch() {

        List<OutboxEvent> events =
                outboxRepository.findEligibleEventsForUpdate(BATCH_SIZE);

        if (events.isEmpty()) {
            return false;
        }

        for (OutboxEvent event : events) {
            log.info(
                    "Instance {} picked OutboxEvent {}",
                    serverPort,
                    event.getId()
            );
            outboxEventProcessor.publishOne(event);
        }

        return true;
    }


}
