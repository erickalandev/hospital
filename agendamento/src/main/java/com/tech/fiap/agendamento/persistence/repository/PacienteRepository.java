package com.tech.fiap.agendamento.persistence.repository;

import com.tech.fiap.agendamento.persistence.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByCpf(String cpf);
    boolean existsByCpfOrEmail(String cpf, String email);
}