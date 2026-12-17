package com.tech.fiap.agendamento.persistence.repository;

import com.tech.fiap.agendamento.persistence.entity.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicoRepository extends JpaRepository<Medico, Long> {
    Optional<Medico> findByCrm(String crm);

    boolean existsByCrmOrEmail(String crm, String email);
}