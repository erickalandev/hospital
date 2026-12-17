package com.tech.fiap.agendamento.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Embeddable
public class Endereco {
    @Column(name = "endereco_rua", nullable = false)
    private String rua;

    @Column(name = "endereco_cidade", nullable = false)
    private String cidade;

    @Column(name = "endereco_estado", nullable = false)
    private String estado;

    @Column(name = "endereco_cep", nullable = false)
    private String cep;

    @Column(name = "endereco_numero", nullable = false)
    private String numero;

    @Column(name = "endereco_complemento")
    private String complemento;

    protected Endereco() {
    }

    public Endereco(
            String rua,
            String cidade,
            String estado,
            String cep,
            String numero,
            String complemento
    ) {
        this.rua = obrigatorio(rua, "endereco.rua");
        this.cidade = obrigatorio(cidade, "endereco.cidade");
        this.estado = obrigatorio(estado, "endereco.estado");
        this.cep = obrigatorio(cep, "endereco.cep");
        this.numero = obrigatorio(numero, "endereco.numero");
        this.complemento = complemento == null ? null : complemento.trim();
    }

    public String getRua() {
        return rua;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public String getCep() {
        return cep;
    }

    public String getNumero() {
        return numero;
    }

    public String getComplemento() {
        return complemento;
    }
}