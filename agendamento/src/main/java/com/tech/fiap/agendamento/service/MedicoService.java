package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.MedicoDTO;
import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.repository.MedicoRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Transactional
@Service
public class MedicoService {
    private final MedicoRepository medicoRepository;

    public MedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    public Medico criar(MedicoDTO dados) {
        try {
            obrigatorio(dados, "Os dados do médico são obrigatórios.");
            Medico medico = new Medico(dados.nome(), dados.email(), dados.contato(), dados.senha(), Boolean.TRUE, dados.crm(), dados.especialidade());

            if (medicoRepository.existsByCrmOrEmail(dados.crm(), dados.email())) {
                throw new EntityExistsException("Já existe um médico cadastrado com esse CRM ou email.");
            }

            return medicoRepository.save(medico);
        } catch (IllegalArgumentException | EntityExistsException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar o medico: " + e.getMessage(), e);
        }
    }
}
