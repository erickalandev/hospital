package com.tech.fiap.agendamento.api;

import com.tech.fiap.agendamento.dto.EnfermeiroDTO;
import com.tech.fiap.agendamento.dto.MedicoDTO;
import com.tech.fiap.agendamento.dto.PacienteDTO;
import com.tech.fiap.agendamento.persistence.entity.Enfermeiro;
import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.entity.Paciente;
import com.tech.fiap.agendamento.service.EnfermeiroService;
import com.tech.fiap.agendamento.service.MedicoService;
import com.tech.fiap.agendamento.service.PacienteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioRestControllerTest {

    @Mock
    private MedicoService medicoService;
    @Mock
    private EnfermeiroService enfermeiroService;
    @Mock
    private PacienteService pacienteService;

    @InjectMocks
    private UsuarioRestController controller;

    @Test
    void cadastrarMedicoDeveDelegarAoServicoERetornarMedicoCriado() {
        MedicoDTO dto = new MedicoDTO("Dr. Silva", "medico@example.com", "11999999999", "CRM-1", "Clínica", "senha");
        Medico medico = new Medico("Dr. Silva", "medico@example.com", "11999999999", "senha", true, "CRM-1", "Clínica");
        when(medicoService.criar(dto)).thenReturn(medico);

        Medico resultado = controller.cadastrarMedico(dto);

        assertSame(medico, resultado);
        verify(medicoService).criar(dto);
    }

    @Test
    void cadastrarEnfermeiroDeveDelegarAoServicoERetornarEnfermeiroCriado() {
        EnfermeiroDTO dto = new EnfermeiroDTO("João", "11988888888", "enfermeiro@example.com", "COREN-1", "Geral", "senha");
        Enfermeiro enfermeiro = new Enfermeiro("João", "enfermeiro@example.com", "11988888888", "senha", true, "COREN-1", "Geral");
        when(enfermeiroService.criar(dto)).thenReturn(enfermeiro);

        Enfermeiro resultado = controller.cadastrarEnfermeiro(dto);

        assertSame(enfermeiro, resultado);
        verify(enfermeiroService).criar(dto);
    }

    @Test
    void cadastrarPacienteDeveDelegarAoServicoERetornarPacienteCriado() {
        PacienteDTO.EnderecoDTO endereco = new PacienteDTO.EnderecoDTO("Rua A", "São Paulo", "SP", "01000-000", "10", "Apto 1");
        PacienteDTO dto = new PacienteDTO("Ana", "ana@example.com", "11977777777", "12345678901", "senha", endereco);
        Paciente paciente = new Paciente("Ana", "ana@example.com", "11977777777", "12345678901", "senha", true, null);
        when(pacienteService.criar(dto)).thenReturn(paciente);

        Paciente resultado = controller.cadastrarPaciente(dto);

        assertSame(paciente, resultado);
        verify(pacienteService).criar(dto);
    }
}

