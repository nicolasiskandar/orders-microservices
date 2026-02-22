package com.example.order.order;

import com.example.amqp.RabbitMQConfig;
import com.example.clients.events.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentProcessedListener {

    private final OrderService orderService;

    @RabbitListener(queues = RabbitMQConfig.ORDER_PAYMENT_PROCESSED_QUEUE, containerFactory = "rabbitListenerContainerFactory")
    public void consume(PaymentProcessedEvent event) {
        log.info("Received payment result for order {} status {}", event.orderId(), event.status());
        orderService.updateOrderStatus(event.orderId(), event.status());
    }
}
