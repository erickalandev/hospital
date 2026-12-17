package com.tech.fiap.agendamento.dto;

import org.springframework.graphql.data.method.annotation.SchemaMapping;

@SchemaMapping("PacienteInput")
public record PacienteDTO (
        String nome,
        String email,
        String contato,
        String cpf,
        String senha,
        EnderecoDTO endereco
) {
    @SchemaMapping("Endereco")
    public record EnderecoDTO (
            String rua,
            String cidade,
            String estado,
            String cep,
            String numero,
            String complemento
    ) {
    }
}
