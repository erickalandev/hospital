package com.tech.fiap.agendamento.persistence.repository;

import com.tech.fiap.agendamento.persistence.entity.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    boolean existsByMedicoCrmAndDataHoraMarcada(String crm, LocalDateTime dataHoraMarcada);

    boolean existsByPacienteCpfAndDataHoraMarcada(String cpf, LocalDateTime dataHoraMarcada);

    boolean existsByEnfermeiroCorenAndDataHoraMarcada(String coren, LocalDateTime dataHoraMarcada);

    boolean existsByMedicoCrmAndDataHoraMarcadaAndIdNot(String crm, LocalDateTime dataHoraMarcada, Long id);

    boolean existsByPacienteCpfAndDataHoraMarcadaAndIdNot(String cpf, LocalDateTime dataHoraMarcada, Long id);

    boolean existsByEnfermeiroCorenAndDataHoraMarcadaAndIdNot(String coren, LocalDateTime dataHoraMarcada, Long id);

    List<Consulta> findByPacienteEmail(String email);


}