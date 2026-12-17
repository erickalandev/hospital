package com.tech.fiap.agendamento.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RabbitMQConfigTest {

    private RabbitMQConfig config;

    @BeforeEach
    void setUp() {
        config = new RabbitMQConfig();
    }

    @Test
    void directExchangeDeveUsarNomeConfiguradoETipoDirect() {
        DirectExchange exchange = config.directExchange();

        assertEquals(RabbitMQConfig.NOTIFICACAO_EXCHANGE_NAME, exchange.getName());
        assertEquals("direct", exchange.getType());
        assertTrue(exchange.isDurable());
        assertFalse(exchange.isAutoDelete());
    }

    @Test
    void queueDeveUsarNomeConfiguradoESerDuravel() {
        Queue queue = config.queue();

        assertEquals(RabbitMQConfig.NOTIFICACAO_QUEUE_NAME, queue.getName());
        assertTrue(queue.isDurable());
        assertFalse(queue.isExclusive());
        assertFalse(queue.isAutoDelete());
    }

    @Test
    void bindingDeveVincularFilaAoExchangeComRoutingKeyConfigurada() {
        DirectExchange exchange = config.directExchange();
        Queue queue = config.queue();

        Binding binding = config.binding(exchange, queue);

        assertEquals(exchange.getName(), binding.getExchange());
        assertEquals(queue.getName(), binding.getDestination());
        assertEquals(RabbitMQConfig.NOTIFICACAO_ROUTING_KEY_ENVIAR, binding.getRoutingKey());
        assertEquals(Binding.DestinationType.QUEUE, binding.getDestinationType());
    }

    @Test
    void jacksonJsonMessageConverterDeveCriarConversorJson() {
        assertInstanceOf(JacksonJsonMessageConverter.class, config.jacksonJsonMessageConverter());
    }

    @Test
    void rabbitTemplateDeveUsarConnectionFactoryEConversorJson() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        JacksonJsonMessageConverter converter = config.jacksonJsonMessageConverter();

        RabbitTemplate rabbitTemplate = config.rabbitTemplate(connectionFactory);

        assertSame(connectionFactory, rabbitTemplate.getConnectionFactory());
        assertInstanceOf(JacksonJsonMessageConverter.class, rabbitTemplate.getMessageConverter());
        assertEquals(converter.getClass(), rabbitTemplate.getMessageConverter().getClass());
    }
}

