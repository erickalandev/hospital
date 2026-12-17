package com.tech.fiap.notificacao.configuration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerEndpoint;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RabbitMQConfigTest {

    private static final String EXCHANGE_NAME = "notificacao_exchange";
    private static final String QUEUE_NAME = "notificacao_email_queue";

    private RabbitMQConfig config;

    @BeforeEach
    void setUp() {
        config = new RabbitMQConfig();
        ReflectionTestUtils.setField(config, "exchangeName", EXCHANGE_NAME);
        ReflectionTestUtils.setField(config, "queueName", QUEUE_NAME);
    }

    @Test
    void directExchangeDeveUsarNomeConfiguradoETipoDirect() {
        DirectExchange exchange = config.directExchange();

        assertEquals(EXCHANGE_NAME, exchange.getName());
        assertEquals("direct", exchange.getType());
        assertTrue(exchange.isDurable());
        assertFalse(exchange.isAutoDelete());
    }

    @Test
    void queueDeveUsarNomeConfiguradoESerDuravel() {
        Queue queue = config.queue();

        assertEquals(QUEUE_NAME, queue.getName());
        assertTrue(queue.isDurable());
        assertFalse(queue.isExclusive());
        assertFalse(queue.isAutoDelete());
    }

    @Test
    void bindingDeveVincularFilaAoExchangeComRoutingKeyConfigurada() {
        Binding binding = config.binding(config.directExchange(), config.queue());

        assertEquals(EXCHANGE_NAME, binding.getExchange());
        assertEquals(QUEUE_NAME, binding.getDestination());
        assertEquals(RabbitMQConfig.ROUTING_KEY_ENVIAR, binding.getRoutingKey());
        assertEquals(Binding.DestinationType.QUEUE, binding.getDestinationType());
    }

    @Test
    void jacksonJsonMessageConverterDeveCriarConversorJson() {
        assertInstanceOf(JacksonJsonMessageConverter.class, config.jacksonJsonMessageConverter());
    }

    @Test
    void rabbitTemplateDeveUsarConnectionFactoryEConversorJson() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);

        RabbitTemplate rabbitTemplate = config.rabbitTemplate(connectionFactory);

        assertSame(connectionFactory, rabbitTemplate.getConnectionFactory());
        assertInstanceOf(JacksonJsonMessageConverter.class, rabbitTemplate.getMessageConverter());
    }

    @Test
    void listenerContainerDeveUsarAckManualEConnectionFactoryConfigurada() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        SimpleRabbitListenerEndpoint endpoint = new SimpleRabbitListenerEndpoint();
        endpoint.setId("manual-ack-test");
        endpoint.setQueueNames(QUEUE_NAME);
        endpoint.setMessageListener(message -> { });

        AbstractMessageListenerContainer container = config
                .manualAckListenerContainerFactory(connectionFactory)
                .createListenerContainer(endpoint);

        assertEquals(AcknowledgeMode.MANUAL, container.getAcknowledgeMode());
        assertSame(connectionFactory, container.getConnectionFactory());
        container.shutdown();
    }
}

