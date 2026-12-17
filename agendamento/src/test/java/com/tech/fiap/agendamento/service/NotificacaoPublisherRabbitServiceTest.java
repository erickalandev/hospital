package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.configuration.RabbitMQConfig;
import com.tech.fiap.agendamento.dto.NotificacaoDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificacaoPublisherRabbitServiceTest {

    @Mock
    private RabbitTemplate rabbitTemplate;
    @InjectMocks
    private NotificacaoPublisherRabbitService service;

    @Test
    void enviarNotificacaoDevePublicarNoExchangeEChaveConfigurados() {
        NotificacaoDTO notificacao = new NotificacaoDTO("Consulta confirmada", "paciente@example.com");

        service.enviarNotificacao(notificacao);

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.NOTIFICACAO_EXCHANGE_NAME),
                eq(RabbitMQConfig.NOTIFICACAO_ROUTING_KEY_ENVIAR),
                same(notificacao)
        );
    }
}

