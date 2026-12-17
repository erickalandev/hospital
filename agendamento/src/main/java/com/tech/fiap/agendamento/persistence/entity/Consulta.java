package com.tech.fiap.agendamento.persistence.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table( uniqueConstraints = {
        @UniqueConstraint(columnNames = {"paciente_id", "data_hora_marcada"}),
        @UniqueConstraint(columnNames = {"medico_id", "data_hora_marcada"}),
        @UniqueConstraint(columnNames = {"enfermeiro_id", "data_hora_marcada"})
})
public class Consulta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medico_id", nullable = false)
    private Medico medico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enfermeiro_id", nullable = false)
    private Enfermeiro enfermeiro;

    @Column(name = "data_hora_marcada", nullable = false)
    private LocalDateTime dataHoraMarcada;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Column(length = 2000)
    private String prescricaoMedica;

    @Column(length = 2000)
    private String observacao;

    protected Consulta() {
    }

    public Consulta(
            Paciente paciente,
            Medico medico,
            Enfermeiro enfermeiro,
            LocalDateTime dataHoraMarcada,
            String descricao
    ) {
        this.paciente = paciente;
        this.medico = medico;
        this.enfermeiro = enfermeiro;
        this.dataHoraMarcada = dataHoraMarcada;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public Enfermeiro getEnfermeiro() {
        return enfermeiro;
    }

    public LocalDateTime getDataHoraMarcada() {
        return dataHoraMarcada;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getPrescricaoMedica() {
        return prescricaoMedica;
    }

    public String getObservacao() {
        return observacao;
    }

    public void atualizar(
            LocalDateTime dataHoraMarcada,
            String descricao,
            String prescricaoMedica,
            String observacao
    ) {
        this.dataHoraMarcada = dataHoraMarcada;
        this.descricao = descricao;
        this.prescricaoMedica = prescricaoMedica;
        this.observacao = observacao;
    }
}
