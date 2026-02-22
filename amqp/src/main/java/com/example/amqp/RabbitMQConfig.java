package com.example.amqp;

import lombok.AllArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@AllArgsConstructor
public class RabbitMQConfig {

    public static final String ORDERS_EXCHANGE = "orders.exchange";
    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";
    public static final String PAYMENT_PROCESSED_ROUTING_KEY = "payment.processed";

    public static final String PAYMENT_ORDER_CREATED_QUEUE = "payment.order-created.queue";
    public static final String ORDER_PAYMENT_PROCESSED_QUEUE = "order.payment-processed.queue";
    public static final String NOTIFICATION_PAYMENT_PROCESSED_QUEUE = "notification.payment-processed.queue";

    private final ConnectionFactory connectionFactory;

    @Bean(name = ORDERS_EXCHANGE)
    public TopicExchange ordersExchange() {
        return new TopicExchange(ORDERS_EXCHANGE);
    }

    @Bean(name = PAYMENT_ORDER_CREATED_QUEUE)
    public Queue paymentOrderCreatedQueue() {
        return new Queue(PAYMENT_ORDER_CREATED_QUEUE, true);
    }

    @Bean(name = ORDER_PAYMENT_PROCESSED_QUEUE)
    public Queue orderPaymentProcessedQueue() {
        return new Queue(ORDER_PAYMENT_PROCESSED_QUEUE, true);
    }

    @Bean(name = NOTIFICATION_PAYMENT_PROCESSED_QUEUE)
    public Queue notificationPaymentProcessedQueue() {
        return new Queue(NOTIFICATION_PAYMENT_PROCESSED_QUEUE, true);
    }

    @Bean
    public Binding paymentOrderCreatedBinding(
            @Qualifier(PAYMENT_ORDER_CREATED_QUEUE) Queue paymentOrderCreatedQueue,
            @Qualifier(ORDERS_EXCHANGE) TopicExchange ordersExchange
    ) {
        return BindingBuilder.bind(paymentOrderCreatedQueue).to(ordersExchange).with(ORDER_CREATED_ROUTING_KEY);
    }

    @Bean
    public Binding orderPaymentProcessedBinding(
            @Qualifier(ORDER_PAYMENT_PROCESSED_QUEUE) Queue orderPaymentProcessedQueue,
            @Qualifier(ORDERS_EXCHANGE) TopicExchange ordersExchange
    ) {
        return BindingBuilder.bind(orderPaymentProcessedQueue).to(ordersExchange).with(PAYMENT_PROCESSED_ROUTING_KEY);
    }

    @Bean
    public Binding notificationPaymentProcessedBinding(
            @Qualifier(NOTIFICATION_PAYMENT_PROCESSED_QUEUE) Queue notificationPaymentProcessedQueue,
            @Qualifier(ORDERS_EXCHANGE) TopicExchange ordersExchange
    ) {
        return BindingBuilder.bind(notificationPaymentProcessedQueue)
                .to(ordersExchange)
                .with(PAYMENT_PROCESSED_ROUTING_KEY);
    }

    @Bean
    @Primary
    public AmqpTemplate amqpTemplate() {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jacksonConverter());
        rabbitTemplate.setObservationEnabled(true);
        return rabbitTemplate;
    }

    @Bean(name = "rabbitListenerContainerFactory")
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory() {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jacksonConverter());
        factory.setContainerCustomizer(container -> container.setObservationEnabled(true));
        return factory;
    }

    @Bean
    public MessageConverter jacksonConverter() {
        return new JacksonJsonMessageConverter();
    }

}
