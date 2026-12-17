package com.tech.fiap.notificacao.service;

import com.tech.fiap.notificacao.dto.NotificacaoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificacaoServiceTest {

    private static final String REMETENTE = "hospital@example.com";

    @Mock
    private JavaMailSender mailSender;

    private NotificacaoService service;

    @BeforeEach
    void setUp() {
        service = new NotificacaoService(mailSender, REMETENTE);
    }

    @Test
    void enviarEmailDeveComporMensagemComRemetenteDestinatarioAssuntoETexto() {
        NotificacaoDTO notificacao = new NotificacaoDTO("Sua consulta foi confirmada.", "paciente@example.com");

        service.enviarEmail(notificacao);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage email = captor.getValue();
        assertEquals(REMETENTE, email.getFrom());
        assertArrayEquals(new String[]{"paciente@example.com"}, email.getTo());
        assertEquals("Notificação do Hospital", email.getSubject());
        assertEquals("Sua consulta foi confirmada.", email.getText());
    }

    @Test
    void enviarEmailDevePropagarFalhaDoProvedorDeEmail() {
        NotificacaoDTO notificacao = new NotificacaoDTO("Mensagem", "paciente@example.com");
        doThrow(new MailSendException("Falha ao enviar e-mail"))
                .when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(MailSendException.class, () -> service.enviarEmail(notificacao));
    }
}

