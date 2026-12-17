package com.tech.fiap.agendamento.persistence.entity;

import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.utils.BCryptHashingUtil;
import jakarta.persistence.*;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    private String email;

    private String contato;

    private String senha;

    @Enumerated(EnumType.STRING)
    private PerfilEnum perfil;

    private boolean ativo;

    protected Usuario() {
    }

    protected Usuario(String nome, String email, String contato, String senha, PerfilEnum perfil, boolean ativo) {
        this.nome = obrigatorio(nome, "nome");
        this.email = obrigatorio(email, "email");
        this.contato = obrigatorio(contato, "contato");
        this.senha = BCryptHashingUtil.hashPassword(obrigatorio(senha, "senha"));
        this.perfil = perfil;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getContato() {
        return contato;
    }

    public String getSenha() {
        return senha;
    }

    public PerfilEnum getPerfil() {
        return perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
