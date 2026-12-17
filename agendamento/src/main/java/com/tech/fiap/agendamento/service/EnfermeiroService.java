package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.EnfermeiroDTO;
import com.tech.fiap.agendamento.persistence.entity.Enfermeiro;
import com.tech.fiap.agendamento.persistence.repository.EnfermeiroRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Transactional
@Service
public class EnfermeiroService {
    private final EnfermeiroRepository enfermeiroRepository;

    public EnfermeiroService(EnfermeiroRepository enfermeiroRepository) {
        this.enfermeiroRepository = enfermeiroRepository;
    }

    public Enfermeiro criar(EnfermeiroDTO dados) {
        try {
            obrigatorio(dados, "Os dados do enfermeiro são obrigatórios.");
            Enfermeiro enfermeiro = new Enfermeiro(dados.nome(), dados.email(), dados.contato(), dados.senha(), Boolean.TRUE, dados.coren(), dados.setor());

            if (enfermeiroRepository.existsByCorenOrEmail(enfermeiro.getCoren(), enfermeiro.getEmail())) {
                throw new IllegalArgumentException("Já existe um enfermeiro cadastrado com esse COREN ou e-mail.");
            }

            return enfermeiroRepository.save(enfermeiro);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar o enfermeiro: " + e.getMessage(), e);
        }
    }
}
