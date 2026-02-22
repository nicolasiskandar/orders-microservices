package com.example.clients.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String customerEmail,
        BigDecimal amount,
        String status,
        Instant createdAt
) {
}
