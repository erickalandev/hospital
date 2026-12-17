package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.EditarConsultaDTO;
import com.tech.fiap.agendamento.dto.RegistrarConsultaDTO;
import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.persistence.entity.Consulta;
import com.tech.fiap.agendamento.persistence.entity.Enfermeiro;
import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.entity.Paciente;
import com.tech.fiap.agendamento.persistence.entity.Usuario;
import com.tech.fiap.agendamento.persistence.repository.ConsultaRepository;
import com.tech.fiap.agendamento.persistence.repository.EnfermeiroRepository;
import com.tech.fiap.agendamento.persistence.repository.MedicoRepository;
import com.tech.fiap.agendamento.persistence.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.EntityNotFoundException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultaServiceTest {
    @Mock
    private ConsultaRepository consultaRepository;
    @Mock
    private PacienteRepository pacienteRepository;
    @Mock
    private MedicoRepository medicoRepository;
    @Mock
    private EnfermeiroRepository enfermeiroRepository;
    @Mock
    private AuthenticationService authenticationService;
    @Mock
    private NotificacaoService notificacaoService;

    private ConsultaService service;

    @BeforeEach
    void setUp() {
        service = new ConsultaService(
                consultaRepository,
                pacienteRepository,
                medicoRepository,
                enfermeiroRepository,
                authenticationService,
                notificacaoService
        );
    }

    @Test
    void registraConsultaFuturaQuandoNaoHaConflito() {
        Paciente paciente = new Paciente("Ana", "ana@example.com", "11999999999", "12345678901", "12345678", true, null);
        Medico medico = new Medico("Dr. Silva", "medico@example.com", "11888888888", "12345678", true, "CRM-1", "Clínica");
        Enfermeiro enfermeiro = new Enfermeiro("João", "enfermeiro@example.com", "11777777777", "12345678", true, "COREN-1", "Geral");
        LocalDateTime dataHora = LocalDateTime.now().plusDays(2).withNano(0);

        when(pacienteRepository.findByCpf(paciente.getCpf())).thenReturn(Optional.of(paciente));
        when(medicoRepository.findByCrm(medico.getCrm())).thenReturn(Optional.of(medico));
        when(enfermeiroRepository.findByCoren(enfermeiro.getCoren())).thenReturn(Optional.of(enfermeiro));
        when(consultaRepository.existsByPacienteCpfAndDataHoraMarcada(paciente.getCpf(), dataHora)).thenReturn(false);
        when(consultaRepository.existsByMedicoCrmAndDataHoraMarcada(medico.getCrm(), dataHora)).thenReturn(false);
        when(consultaRepository.existsByEnfermeiroCorenAndDataHoraMarcada(enfermeiro.getCoren(), dataHora)).thenReturn(false);
        when(consultaRepository.save(any(Consulta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Consulta result = service.registrar(new RegistrarConsultaDTO(
                paciente.getCpf(),
                medico.getCrm(),
                enfermeiro.getCoren(),
                dataHora.toString(),
                "Consulta de rotina"
        ));

        assertEquals(paciente, result.getPaciente());
        assertEquals(medico, result.getMedico());
        assertEquals(enfermeiro, result.getEnfermeiro());
        assertEquals(dataHora, result.getDataHoraMarcada());
        verify(consultaRepository).save(any(Consulta.class));
        verify(notificacaoService).enviarNotificacaoConsulta(result, "criada");
        verify(authenticationService).validaPerfil(List.of(PerfilEnum.ENFERMEIRO));
    }

    @Test
    void rejeitaConsultaComDataPassada() {
        RegistrarConsultaDTO dados = new RegistrarConsultaDTO(
                "12345678901", "CRM-1", "COREN-1", LocalDateTime.now().minusDays(1).toString(), "Consulta"
        );

        assertThrows(IllegalArgumentException.class, () -> service.registrar(dados));
        verify(pacienteRepository, never()).findByCpf(any());
        verify(consultaRepository, never()).save(any());
    }

    @Test
    void rejeitaRegistroQuandoPacienteNaoExiste() {
        LocalDateTime dataHora = LocalDateTime.now().plusDays(2).withNano(0);
        when(pacienteRepository.findByCpf("12345678901")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.registrar(new RegistrarConsultaDTO(
                "12345678901", "CRM-1", "COREN-1", dataHora.toString(), "Consulta"
        )));

        verify(consultaRepository, never()).save(any());
        verify(notificacaoService, never()).enviarNotificacaoConsulta(any(), any());
    }

    @Test
    void rejeitaRegistroQuandoExisteConflitoDeHorario() {
        Paciente paciente = new Paciente("Ana", "ana@example.com", "11999999999", "12345678901", "12345678", true, null);
        Medico medico = new Medico("Dr. Silva", "medico@example.com", "11888888888", "12345678", true, "CRM-1", "Clínica");
        Enfermeiro enfermeiro = new Enfermeiro("João", "enfermeiro@example.com", "11777777777", "12345678", true, "COREN-1", "Geral");
        LocalDateTime dataHora = LocalDateTime.now().plusDays(2).withNano(0);
        when(pacienteRepository.findByCpf(paciente.getCpf())).thenReturn(Optional.of(paciente));
        when(medicoRepository.findByCrm(medico.getCrm())).thenReturn(Optional.of(medico));
        when(enfermeiroRepository.findByCoren(enfermeiro.getCoren())).thenReturn(Optional.of(enfermeiro));
        when(consultaRepository.existsByPacienteCpfAndDataHoraMarcada(paciente.getCpf(), dataHora)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.registrar(new RegistrarConsultaDTO(
                paciente.getCpf(), medico.getCrm(), enfermeiro.getCoren(), dataHora.toString(), "Consulta"
        )));

        verify(consultaRepository, never()).save(any());
    }

    @Test
    void editarDeveAtualizarConsultaPreservarCamposNulosESolicitarNotificacao() {
        Consulta consulta = criarConsulta();
        LocalDateTime dataHora = LocalDateTime.now().plusDays(3).withNano(0);
        when(consultaRepository.findById(42L)).thenReturn(Optional.of(consulta));
        when(consultaRepository.existsByPacienteCpfAndDataHoraMarcadaAndIdNot(
                consulta.getPaciente().getCpf(), dataHora, 42L)).thenReturn(false);
        when(consultaRepository.existsByMedicoCrmAndDataHoraMarcadaAndIdNot(
                consulta.getMedico().getCrm(), dataHora, 42L)).thenReturn(false);
        when(consultaRepository.existsByEnfermeiroCorenAndDataHoraMarcadaAndIdNot(
                consulta.getEnfermeiro().getCoren(), dataHora, 42L)).thenReturn(false);
        when(consultaRepository.save(consulta)).thenReturn(consulta);

        Consulta resultado = service.editar(new EditarConsultaDTO("42", dataHora.toString(), "Nova descrição", null, null));

        assertEquals(dataHora, resultado.getDataHoraMarcada());
        assertEquals("Nova descrição", resultado.getDescricao());
        assertEquals("Prescrição atual", resultado.getPrescricaoMedica());
        assertEquals("Observação atual", resultado.getObservacao());
        verify(notificacaoService).enviarNotificacaoConsulta(consulta, "editada");
        verify(authenticationService).validaPerfil(List.of(PerfilEnum.MEDICO));
    }

    @Test
    void editarDeveLancarExcecaoQuandoConsultaNaoExiste() {
        when(consultaRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.editar(new EditarConsultaDTO("42", null, null, null, null)));

        verify(consultaRepository, never()).save(any());
    }

    @Test
    void buscarPorIdDeveRetornarConsultaEncontrada() {
        Consulta consulta = criarConsulta();
        when(consultaRepository.findById(42L)).thenReturn(Optional.of(consulta));

        assertEquals(consulta, service.buscarPorId("42"));
        verify(authenticationService).validaPerfil(List.of(PerfilEnum.MEDICO, PerfilEnum.ENFERMEIRO));
    }

    @Test
    void buscarPorIdDeveRejeitarIdentificadorInvalido() {
        assertThrows(IllegalArgumentException.class, () -> service.buscarPorId("invalido"));
        verify(consultaRepository, never()).findById(any());
    }

    @Test
    void buscarTodasDeveFiltrarPeloEmailQuandoUsuarioForPaciente() {
        Usuario paciente = org.mockito.Mockito.mock(Usuario.class);
        List<Consulta> consultas = List.of(criarConsulta());
        when(authenticationService.getAuthentication()).thenReturn(paciente);
        when(paciente.getPerfil()).thenReturn(PerfilEnum.PACIENTE);
        when(paciente.getEmail()).thenReturn("ana@example.com");
        when(consultaRepository.findByPacienteEmail("ana@example.com")).thenReturn(consultas);

        assertEquals(consultas, service.buscarTodas());
        verify(consultaRepository).findByPacienteEmail("ana@example.com");
        verify(consultaRepository, never()).findAll();
    }

    @Test
    void buscarTodasDeveRetornarTodasConsultasParaProfissional() {
        Usuario medico = org.mockito.Mockito.mock(Usuario.class);
        List<Consulta> consultas = List.of(criarConsulta());
        when(authenticationService.getAuthentication()).thenReturn(medico);
        when(medico.getPerfil()).thenReturn(PerfilEnum.MEDICO);
        when(consultaRepository.findAll()).thenReturn(consultas);

        assertEquals(consultas, service.buscarTodas());
        verify(consultaRepository).findAll();
        verify(consultaRepository, never()).findByPacienteEmail(any());
    }

    private Consulta criarConsulta() {
        Paciente paciente = new Paciente("Ana", "ana@example.com", "11999999999", "12345678901", "12345678", true, null);
        Medico medico = new Medico("Dr. Silva", "medico@example.com", "11888888888", "12345678", true, "CRM-1", "Clínica");
        Enfermeiro enfermeiro = new Enfermeiro("João", "enfermeiro@example.com", "11777777777", "12345678", true, "COREN-1", "Geral");
        Consulta consulta = new Consulta(paciente, medico, enfermeiro, LocalDateTime.now().plusDays(2), "Consulta original");
        consulta.atualizar(consulta.getDataHoraMarcada(), consulta.getDescricao(), "Prescrição atual", "Observação atual");
        return consulta;
    }
}