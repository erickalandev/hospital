package com.tech.fiap.agendamento.persistence.entity;

import com.tech.fiap.agendamento.enums.PerfilEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Entity
public class Paciente extends Usuario {
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Embedded
    private Endereco endereco;

    protected Paciente() {
    }

    public Paciente(String nome, String email, String contato, String cpf, String senha, boolean ativo, Endereco endereco) {
        super(nome, email, contato, senha, PerfilEnum.PACIENTE, ativo);
        this.cpf = obrigatorio(cpf, "cpf");
        this.endereco = endereco;
    }

    public String getCpf() {
        return cpf;
    }

    public Endereco getEndereco() {
        return endereco;
    }
}