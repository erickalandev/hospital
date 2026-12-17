package com.tech.fiap.agendamento.persistence.entity;

import com.tech.fiap.agendamento.enums.PerfilEnum;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Entity
public class Enfermeiro extends Usuario {
    @Column(nullable = false, unique = true)
    private String coren;

    @Column(nullable = false)
    private String setor;

    protected Enfermeiro() {
    }

    public Enfermeiro(String nome, String email, String contato, String senha, boolean ativo, String coren, String setor) {
        super(nome, email, contato, senha, PerfilEnum.ENFERMEIRO, ativo);
        this.coren = obrigatorio(coren, "coren");
        this.setor = obrigatorio(setor, "setor");
    }

    public String getCoren() {
        return coren;
    }

    public String getSetor() {
        return setor;
    }
}