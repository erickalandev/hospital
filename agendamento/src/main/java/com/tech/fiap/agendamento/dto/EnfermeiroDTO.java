package com.tech.fiap.agendamento.dto;

import org.springframework.graphql.data.method.annotation.SchemaMapping;

@SchemaMapping("EnfermeiroInput")
public record EnfermeiroDTO(
        String nome,
        String contato,
        String email,
        String coren,
        String setor,
        String senha
) {
}
