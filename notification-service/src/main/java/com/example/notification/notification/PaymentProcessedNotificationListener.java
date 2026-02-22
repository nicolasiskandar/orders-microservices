package com.example.notification.notification;

import com.example.amqp.RabbitMQConfig;
import com.example.clients.events.PaymentProcessedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentProcessedNotificationListener {

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_PAYMENT_PROCESSED_QUEUE, containerFactory = "rabbitListenerContainerFactory")
    public void handle(PaymentProcessedEvent event) {
        log.info(
                "Sending {} notification for order {} to {}",
                event.status(),
                event.orderId(),
                event.customerEmail()
        );
    }
}
