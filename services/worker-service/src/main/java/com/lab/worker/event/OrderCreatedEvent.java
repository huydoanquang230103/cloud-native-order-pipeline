package com.lab.worker.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        UUID orderId,
        String customerName,
        BigDecimal amount,
        String attachmentKey,
        Instant createdAt
) {}
