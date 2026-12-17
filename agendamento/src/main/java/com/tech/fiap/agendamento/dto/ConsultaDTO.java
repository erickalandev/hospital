package com.tech.fiap.agendamento.dto;

import org.springframework.graphql.data.method.annotation.SchemaMapping;

@SchemaMapping("Consulta")
public record ConsultaDTO(
    String id,
    MedicoDTO medico,
    PacienteDTO paciente,
    EnfermeiroDTO enfermeiro,
    String dataHoraMarcada,
    String descricao,
    String prescricaoMedica,
    String observacao
) {
}
