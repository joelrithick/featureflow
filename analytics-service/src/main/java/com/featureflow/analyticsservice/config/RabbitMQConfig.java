package com.featureflow.analyticsservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "featureflow.events";

    // Queues
    public static final String QUEUE_EVALUATED    = "analytics.flag.evaluated";
    public static final String QUEUE_FLAG_EVENTS  = "analytics.flag.lifecycle";

    // Dead-letter exchange and queues
    public static final String DLX               = "featureflow.events.dlx";
    public static final String DLQ_EVALUATED     = "analytics.flag.evaluated.dlq";
    public static final String DLQ_FLAG_EVENTS   = "analytics.flag.lifecycle.dlq";

    @Bean
    public TopicExchange featureflowExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    // Evaluated events queue with DLQ
    @Bean
    public Queue evaluatedQueue() {
        return QueueBuilder.durable(QUEUE_EVALUATED)
            .withArgument("x-dead-letter-exchange", DLX)
            .withArgument("x-dead-letter-routing-key", DLQ_EVALUATED)
            .build();
    }

    @Bean
    public Queue evaluatedDlq() {
        return QueueBuilder.durable(DLQ_EVALUATED).build();
    }

    @Bean
    public Binding evaluatedBinding(Queue evaluatedQueue, TopicExchange featureflowExchange) {
        return BindingBuilder.bind(evaluatedQueue).to(featureflowExchange).with("flag.evaluated");
    }

    @Bean
    public Binding evaluatedDlqBinding(Queue evaluatedDlq, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(evaluatedDlq).to(deadLetterExchange).with(DLQ_EVALUATED);
    }

    // Lifecycle events queue (created, updated, enabled, disabled) with DLQ
    @Bean
    public Queue flagLifecycleQueue() {
        return QueueBuilder.durable(QUEUE_FLAG_EVENTS)
            .withArgument("x-dead-letter-exchange", DLX)
            .withArgument("x-dead-letter-routing-key", DLQ_FLAG_EVENTS)
            .build();
    }

    @Bean
    public Queue flagLifecycleDlq() {
        return QueueBuilder.durable(DLQ_FLAG_EVENTS).build();
    }

    @Bean
    public Binding flagLifecycleBinding(Queue flagLifecycleQueue, TopicExchange featureflowExchange) {
        return BindingBuilder.bind(flagLifecycleQueue).to(featureflowExchange).with("flag.*");
    }

    @Bean
    public Binding flagLifecycleDlqBinding(Queue flagLifecycleDlq, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(flagLifecycleDlq).to(deadLetterExchange).with(DLQ_FLAG_EVENTS);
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
