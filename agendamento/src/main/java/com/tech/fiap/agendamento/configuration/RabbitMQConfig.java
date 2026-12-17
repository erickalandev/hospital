package com.tech.fiap.agendamento.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String NOTIFICACAO_EXCHANGE_NAME = "notificacao_exchange";
    public static final String NOTIFICACAO_QUEUE_NAME = "notificacao_queue";
    public static final String NOTIFICACAO_ROUTING_KEY_ENVIAR = "notificacao.enviar";

    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(NOTIFICACAO_EXCHANGE_NAME);
    }

    @Bean
    public Queue queue() {
        return new Queue(NOTIFICACAO_QUEUE_NAME, true);
    }

    @Bean
    public Binding binding(DirectExchange directExchange, Queue queue) {
        return BindingBuilder.bind(queue).to(directExchange).with(NOTIFICACAO_ROUTING_KEY_ENVIAR);
    }

    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jacksonJsonMessageConverter());
        return rabbitTemplate;
    }
}
