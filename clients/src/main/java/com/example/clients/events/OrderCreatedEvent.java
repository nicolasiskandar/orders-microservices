package com.example.clients.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID orderId,
        String customerEmail,
        BigDecimal amount,
        Instant createdAt
) {
}
