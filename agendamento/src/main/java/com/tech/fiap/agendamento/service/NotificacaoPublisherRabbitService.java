package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.configuration.RabbitMQConfig;
import com.tech.fiap.agendamento.dto.NotificacaoDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoPublisherRabbitService {

    private final RabbitTemplate rabbitTemplate;

    public NotificacaoPublisherRabbitService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void enviarNotificacao(NotificacaoDTO notificacao) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTIFICACAO_EXCHANGE_NAME,
                RabbitMQConfig.NOTIFICACAO_ROUTING_KEY_ENVIAR,
                notificacao
        );
    }
}
