package com.tech.fiap.notificacao.consumer;

import com.rabbitmq.client.Channel;
import com.tech.fiap.notificacao.dto.NotificacaoDTO;
import com.tech.fiap.notificacao.service.NotificacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacaoConsumer {

    private final Logger logger = LoggerFactory.getLogger(NotificacaoConsumer.class);
    private final NotificacaoService notificacaoService;

    public NotificacaoConsumer(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @RabbitListener(queues = "${notificacao.rabbitmq.queue}", containerFactory = "manualAckListenerContainerFactory")
    public void consumirMensagem(NotificacaoDTO notificacaoDTO, Message message, Channel channel) {
        try {
            logger.info("Processando mensagem: {}", notificacaoDTO);
            notificacaoService.enviarEmail(notificacaoDTO);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            logger.info("Mensagem processada com sucesso");
        } catch (Exception e) {
            logger.error("Erro ao processar a mensagem: {}", notificacaoDTO, e);
        }
    }
}
