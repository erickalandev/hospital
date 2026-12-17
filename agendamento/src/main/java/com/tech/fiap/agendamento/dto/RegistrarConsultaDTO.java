package com.tech.fiap.agendamento.dto;


import org.springframework.graphql.data.method.annotation.SchemaMapping;

@SchemaMapping("RegistrarConsultaInput")
public record RegistrarConsultaDTO(
        String cpfPaciente,
        String crmMedico,
        String corenEnfermeiro,
        String dataHoraMarcada,
        String descricao
) {
}
