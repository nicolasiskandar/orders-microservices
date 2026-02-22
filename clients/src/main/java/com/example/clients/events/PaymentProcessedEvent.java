package com.example.clients.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentProcessedEvent(
        UUID orderId,
        String customerEmail,
        BigDecimal amount,
        String status,
        Instant processedAt
) {
}
