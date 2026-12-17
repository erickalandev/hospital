package com.tech.fiap.notificacao.consumer;

import com.rabbitmq.client.Channel;
import com.tech.fiap.notificacao.dto.NotificacaoDTO;
import com.tech.fiap.notificacao.service.NotificacaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificacaoConsumerTest {

    private static final long DELIVERY_TAG = 123L;

    @Mock
    private NotificacaoService notificacaoService;
    @Mock
    private Channel channel;

    @InjectMocks
    private NotificacaoConsumer consumer;

    @Test
    void consumirMensagemDeveEnviarEmailEConfirmarMensagem() throws IOException {
        NotificacaoDTO notificacao = new NotificacaoDTO("Consulta confirmada", "paciente@example.com");
        Message message = criarMensagem();

        consumer.consumirMensagem(notificacao, message, channel);

        verify(notificacaoService).enviarEmail(notificacao);
        verify(channel).basicAck(DELIVERY_TAG, false);
    }

    @Test
    void consumirMensagemNaoDeveConfirmarQuandoEnvioDeEmailFalha() throws IOException {
        NotificacaoDTO notificacao = new NotificacaoDTO("Consulta confirmada", "paciente@example.com");
        Message message = criarMensagem();
        doThrow(new IllegalStateException("Falha no envio do e-mail"))
                .when(notificacaoService).enviarEmail(notificacao);

        assertDoesNotThrow(() -> consumer.consumirMensagem(notificacao, message, channel));

        verify(notificacaoService).enviarEmail(notificacao);
        verify(channel, never()).basicAck(DELIVERY_TAG, false);
    }

    @Test
    void consumirMensagemDeveSuprimirFalhaAoConfirmarMensagem() throws IOException {
        NotificacaoDTO notificacao = new NotificacaoDTO("Consulta confirmada", "paciente@example.com");
        Message message = criarMensagem();
        doThrow(new IOException("Falha no ACK")).when(channel).basicAck(DELIVERY_TAG, false);

        assertDoesNotThrow(() -> consumer.consumirMensagem(notificacao, message, channel));

        verify(notificacaoService).enviarEmail(notificacao);
        verify(channel).basicAck(DELIVERY_TAG, false);
    }

    private Message criarMensagem() {
        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(DELIVERY_TAG);
        return new Message(new byte[0], properties);
    }
}


