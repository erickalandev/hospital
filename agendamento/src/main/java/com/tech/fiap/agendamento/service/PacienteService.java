package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.PacienteDTO;
import com.tech.fiap.agendamento.persistence.entity.Endereco;
import com.tech.fiap.agendamento.persistence.entity.Paciente;
import com.tech.fiap.agendamento.persistence.repository.PacienteRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.obrigatorio;

@Transactional
@Service
public class PacienteService {
    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public Paciente criar(PacienteDTO dados) {
        try {
            obrigatorio(dados, "Os dados do paciente são obrigatórios.");
            Paciente paciente = getPaciente(dados);

            if (pacienteRepository.existsByCpfOrEmail(dados.cpf(), dados.email())) {
                throw new EntityExistsException("Já existe um paciente cadastrado com esse CPF ou e-mail.");
            }

            return pacienteRepository.save(paciente);
        } catch (IllegalArgumentException | EntityExistsException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar o paciente: " + e.getMessage(), e);
        }
    }

    private static @NonNull Paciente getPaciente(PacienteDTO dados) {
        PacienteDTO.EnderecoDTO enderecoDTO = obrigatorio(dados.endereco(), "Os dados do endereço são obrigatórios.");
        Endereco endereco = new Endereco(
                enderecoDTO.rua(),
                enderecoDTO.cidade(),
                enderecoDTO.estado(),
                enderecoDTO.cep(),
                enderecoDTO.numero(),
                enderecoDTO.complemento()
        );

        return new Paciente(dados.nome(), dados.email(), dados.contato(), dados.cpf(), dados.senha(), Boolean.TRUE, endereco);
    }
}
