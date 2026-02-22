package com.example.order.order;

import com.example.amqp.RabbitMQConfig;
import com.example.amqp.RabbitMQMessageProducer;
import com.example.clients.events.OrderCreatedEvent;
import com.example.clients.order.CreateOrderRequest;
import com.example.clients.order.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RabbitMQMessageProducer messageProducer;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        OrderEntity order = orderRepository.save(OrderEntity.builder()
                .customerEmail(request.customerEmail())
                .amount(request.amount())
                .status(OrderStatus.PENDING)
                .createdAt(Instant.now())
                .build());

        messageProducer.publish(
                new OrderCreatedEvent(order.getId(), order.getCustomerEmail(), order.getAmount(), order.getCreatedAt()),
                RabbitMQConfig.ORDERS_EXCHANGE,
                RabbitMQConfig.ORDER_CREATED_ROUTING_KEY
        );

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void updateOrderStatus(UUID orderId, String paymentStatus) {
        orderRepository.findById(orderId).ifPresent(order -> {
            if ("SUCCESS".equalsIgnoreCase(paymentStatus)) {
                order.setStatus(OrderStatus.PAYMENT_COMPLETED);
            } else {
                order.setStatus(OrderStatus.PAYMENT_FAILED);
            }
        });
    }

    private OrderResponse toResponse(OrderEntity order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerEmail(),
                order.getAmount(),
                order.getStatus().name(),
                order.getCreatedAt()
        );
    }
}
