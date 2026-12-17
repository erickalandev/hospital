package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.NotificacaoDTO;
import com.tech.fiap.agendamento.persistence.entity.Consulta;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService {

    private final NotificacaoPublisherRabbitService notificacaoPublisherRabbitService;

    public NotificacaoService(NotificacaoPublisherRabbitService notificacaoPublisherRabbitService) {
        this.notificacaoPublisherRabbitService = notificacaoPublisherRabbitService;
    }

    public void enviarNotificacaoConsulta(Consulta consulta, String status) {
        String mensagem = String.format(
                """
                    Sua consulta foi %s.\s
                    Dados da consulta:\s
                    Data e Hora: %s
                    Médico: %s
                    Enfermeiro: %s
                    Descrição: %s
                    Prescrição Médica: %s
                    Observação: %s
                """,
                status,
                consulta.getDataHoraMarcada(),
                consulta.getMedico().getNome(),
                consulta.getEnfermeiro().getNome(),
                consulta.getDescricao(),
                consulta.getPrescricaoMedica(),
                consulta.getObservacao()
        );

        NotificacaoDTO notificacaoDTO = new NotificacaoDTO(
                mensagem,
                consulta.getPaciente().getEmail()
        );

        notificacaoPublisherRabbitService.enviarNotificacao(notificacaoDTO);
    }
}
