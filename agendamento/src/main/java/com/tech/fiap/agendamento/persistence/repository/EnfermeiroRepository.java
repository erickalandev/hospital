package com.tech.fiap.agendamento.persistence.repository;

import com.tech.fiap.agendamento.persistence.entity.Enfermeiro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnfermeiroRepository extends JpaRepository<Enfermeiro, Long> {
    Optional<Enfermeiro> findByCoren(String coren);

    boolean existsByCorenOrEmail(String coren, String email);
}