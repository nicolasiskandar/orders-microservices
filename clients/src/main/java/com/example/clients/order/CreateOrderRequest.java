package com.example.clients.order;

import java.math.BigDecimal;

public record CreateOrderRequest(String customerEmail, BigDecimal amount) {
}
