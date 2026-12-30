package com.capg.mentor.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "mentor.exchange";
    public static final String QUEUE = "mentor_notification.queue";
    public static final String ROUTING_KEY = "mentor.key";

    @Bean
    public Queue mentorQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public DirectExchange mentorExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Binding mentorBinding() {
        return BindingBuilder.bind(mentorQueue()).to(mentorExchange()).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
