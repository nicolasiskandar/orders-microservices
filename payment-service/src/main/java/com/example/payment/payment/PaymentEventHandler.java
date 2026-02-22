package com.example.payment.payment;

import com.example.amqp.RabbitMQConfig;
import com.example.amqp.RabbitMQMessageProducer;
import com.example.clients.events.OrderCreatedEvent;
import com.example.clients.events.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventHandler {

    private final RabbitMQMessageProducer messageProducer;

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_ORDER_CREATED_QUEUE, containerFactory = "rabbitListenerContainerFactory")
    public void processPayment(OrderCreatedEvent event) {
        String status = event.amount().signum() > 0 ? "SUCCESS" : "FAILED";
        log.info("Processing payment for order {} with amount {} -> {}", event.orderId(), event.amount(), status);

        messageProducer.publish(
                new PaymentProcessedEvent(
                        event.orderId(),
                        event.customerEmail(),
                        event.amount(),
                        status,
                        Instant.now()
                ),
                RabbitMQConfig.ORDERS_EXCHANGE,
                RabbitMQConfig.PAYMENT_PROCESSED_ROUTING_KEY
        );
    }
}
