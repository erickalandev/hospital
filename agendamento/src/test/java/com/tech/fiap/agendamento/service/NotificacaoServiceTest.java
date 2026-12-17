package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.NotificacaoDTO;
import com.tech.fiap.agendamento.persistence.entity.Consulta;
import com.tech.fiap.agendamento.persistence.entity.Enfermeiro;
import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.entity.Paciente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificacaoServiceTest {

    @Mock
    private NotificacaoPublisherRabbitService publisher;
    @InjectMocks
    private NotificacaoService service;

    @Test
    void enviarNotificacaoConsultaDevePublicarMensagemComDadosDaConsulta() {
        Consulta consulta = org.mockito.Mockito.mock(Consulta.class);
        Paciente paciente = org.mockito.Mockito.mock(Paciente.class);
        Medico medico = org.mockito.Mockito.mock(Medico.class);
        Enfermeiro enfermeiro = org.mockito.Mockito.mock(Enfermeiro.class);
        LocalDateTime dataHora = LocalDateTime.of(2030, 5, 20, 14, 30);

        when(consulta.getPaciente()).thenReturn(paciente);
        when(paciente.getEmail()).thenReturn("paciente@example.com");
        when(consulta.getMedico()).thenReturn(medico);
        when(medico.getNome()).thenReturn("Dra. Ana");
        when(consulta.getEnfermeiro()).thenReturn(enfermeiro);
        when(enfermeiro.getNome()).thenReturn("João");
        when(consulta.getDataHoraMarcada()).thenReturn(dataHora);
        when(consulta.getDescricao()).thenReturn("Consulta de rotina");
        when(consulta.getPrescricaoMedica()).thenReturn("Repouso");
        when(consulta.getObservacao()).thenReturn("Retorno em 30 dias");

        service.enviarNotificacaoConsulta(consulta, "confirmada");

        ArgumentCaptor<NotificacaoDTO> captor = ArgumentCaptor.forClass(NotificacaoDTO.class);
        verify(publisher).enviarNotificacao(captor.capture());
        NotificacaoDTO notificacao = captor.getValue();
        assertEquals("paciente@example.com", notificacao.destinatario());
        assertTrue(notificacao.mensagem().contains("confirmada"));
        assertTrue(notificacao.mensagem().contains(dataHora.toString()));
        assertTrue(notificacao.mensagem().contains("Dra. Ana"));
        assertTrue(notificacao.mensagem().contains("João"));
        assertTrue(notificacao.mensagem().contains("Consulta de rotina"));
        assertTrue(notificacao.mensagem().contains("Repouso"));
        assertTrue(notificacao.mensagem().contains("Retorno em 30 dias"));
    }
}

