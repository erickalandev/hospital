package com.tech.fiap.agendamento.dto;

import org.springframework.graphql.data.method.annotation.SchemaMapping;

@SchemaMapping("EditarConsultaInput")
public record EditarConsultaDTO(
        String idConsulta,
        String dataHoraMarcada,
        String descricao,
        String prescricaoMedica,
        String observacao
) {
}
