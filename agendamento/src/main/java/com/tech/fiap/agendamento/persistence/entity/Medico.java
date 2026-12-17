package com.tech.fiap.agendamento.persistence.entity;

import com.tech.fiap.agendamento.enums.PerfilEnum;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Entity
public class Medico extends Usuario {
    @Column(nullable = false, unique = true)
    private String crm;

    @Column(nullable = false)
    private String especialidade;

    protected Medico() {
    }

    public Medico(String nome, String email, String contato, String senha, boolean ativo, String crm, String especialidade) {
        super(nome, email, contato, senha, PerfilEnum.MEDICO, ativo);
        this.crm = obrigatorio(crm, "crm");
        this.especialidade = obrigatorio(especialidade, "especialidade");
    }

    public String getCrm() {
        return crm;
    }

    public String getEspecialidade() {
        return especialidade;
    }
}