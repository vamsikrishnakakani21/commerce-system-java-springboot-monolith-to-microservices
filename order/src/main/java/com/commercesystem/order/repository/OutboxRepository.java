package com.commercesystem.order.repository;

import com.commercesystem.order.entity.OutboxEvent;
import com.commercesystem.order.entity.OutboxStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OutboxRepository
        extends JpaRepository<OutboxEvent, Long> {

    Page<OutboxEvent> findByStatus(OutboxStatus status, Pageable pageable);

    @Query("""
       SELECT e
       FROM OutboxEvent e
       WHERE e.status = :status
         AND (
              e.nextRetryAt IS NULL
              OR e.nextRetryAt <= :currentTime
         )
       """)
    Page<OutboxEvent> findEligibleEvents(
            @Param("status") OutboxStatus status,
            @Param("currentTime") LocalDateTime currentTime,
            Pageable pageable
    );

    @Query(value = """
            SELECT *
            FROM outbox_event
            WHERE status = 'NEW'
              AND (
                    next_retry_at IS NULL
                    OR next_retry_at <= CURRENT_TIMESTAMP
                  )
            ORDER BY id
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """,
            nativeQuery = true)
    List<OutboxEvent> findEligibleEventsForUpdate(
            @Param("batchSize") int batchSize
    );
}
