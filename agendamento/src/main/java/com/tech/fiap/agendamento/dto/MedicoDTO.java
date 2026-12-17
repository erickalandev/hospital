package com.tech.fiap.agendamento.dto;

import org.springframework.graphql.data.method.annotation.SchemaMapping;

@SchemaMapping("MedicoInput")
public record MedicoDTO(
        String nome,
        String email,
        String contato,
        String crm,
        String especialidade,
        String senha
) {
}
