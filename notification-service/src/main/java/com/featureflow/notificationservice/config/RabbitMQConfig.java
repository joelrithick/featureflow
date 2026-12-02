package com.featureflow.notificationservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "featureflow.events";
    public static final String QUEUE_NOTIFICATIONS  = "notification.flag.lifecycle";
    public static final String DLX                  = "featureflow.events.dlx";
    public static final String DLQ_NOTIFICATIONS    = "notification.flag.lifecycle.dlq";

    @Bean
    public TopicExchange featureflowExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(QUEUE_NOTIFICATIONS)
            .withArgument("x-dead-letter-exchange", DLX)
            .withArgument("x-dead-letter-routing-key", DLQ_NOTIFICATIONS)
            .build();
    }

    @Bean
    public Queue notificationDlq() {
        return QueueBuilder.durable(DLQ_NOTIFICATIONS).build();
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange featureflowExchange) {
        // Listen for all flag lifecycle events (created, updated, enabled, disabled)
        return BindingBuilder.bind(notificationQueue).to(featureflowExchange).with("flag.#");
    }

    @Bean
    public Binding notificationDlqBinding(Queue notificationDlq, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(notificationDlq).to(deadLetterExchange).with(DLQ_NOTIFICATIONS);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                          Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
