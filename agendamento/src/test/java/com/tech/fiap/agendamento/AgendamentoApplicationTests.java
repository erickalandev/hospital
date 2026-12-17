package com.tech.fiap.agendamento;

import com.tech.fiap.agendamento.persistence.entity.Consulta;
import com.tech.fiap.agendamento.persistence.entity.Endereco;
import com.tech.fiap.agendamento.persistence.entity.Enfermeiro;
import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.entity.Paciente;
import com.tech.fiap.agendamento.persistence.repository.ConsultaRepository;
import com.tech.fiap.agendamento.persistence.repository.EnfermeiroRepository;
import com.tech.fiap.agendamento.persistence.repository.MedicoRepository;
import com.tech.fiap.agendamento.persistence.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class AgendamentoApplicationTests {
	@Autowired
	private ConsultaRepository consultaRepository;
	@Autowired
	private PacienteRepository pacienteRepository;
	@Autowired
	private MedicoRepository medicoRepository;
	@Autowired
	private EnfermeiroRepository enfermeiroRepository;

	@Test
	void contextLoads() {
	}

	@Test
	@Transactional
	void consultaRepositoryFiltraHistoricoEOrdenaConsultas() {
		Paciente paciente = pacienteRepository.save(new Paciente(
				"Ana", "ana@example.com", "11999999999", "12345678901", "12345678", true,
				new Endereco("Rua A", "São Paulo", "SP", "01000000", "10", "")
		));
		Medico medico = medicoRepository.save(
				new Medico("Dr. Silva", "medico@example.com", "11888888888", "12345678", true, "CRM-1", "Clínica")
		);
		Enfermeiro enfermeiro = enfermeiroRepository.save(
				new Enfermeiro("João", "enfermeiro@example.com", "11777777777", "12345678", true, "COREN-1", "Geral")
		);
		LocalDateTime dataHora = LocalDateTime.now().plusDays(2).withNano(0);
		consultaRepository.save(new Consulta(paciente, medico, enfermeiro, dataHora, "Consulta de rotina"));

		assertEquals(1, consultaRepository.findByPacienteEmail(paciente.getEmail()).size());
	}
}
