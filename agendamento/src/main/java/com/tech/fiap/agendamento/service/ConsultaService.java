package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.EditarConsultaDTO;
import com.tech.fiap.agendamento.dto.NotificacaoDTO;
import com.tech.fiap.agendamento.dto.RegistrarConsultaDTO;
import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.persistence.entity.*;
import com.tech.fiap.agendamento.persistence.repository.ConsultaRepository;
import com.tech.fiap.agendamento.persistence.repository.EnfermeiroRepository;
import com.tech.fiap.agendamento.persistence.repository.MedicoRepository;
import com.tech.fiap.agendamento.persistence.repository.PacienteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.tech.fiap.agendamento.utils.ValidacaoCampoUtil.*;

@Service
@Transactional
public class ConsultaService {
    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final EnfermeiroRepository enfermeiroRepository;
    private final AuthenticationService authenticationService;
    private final NotificacaoService notificacaoService;

    public ConsultaService(
            ConsultaRepository consultaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository,
            EnfermeiroRepository enfermeiroRepository,
            AuthenticationService authenticationService,
            NotificacaoService notificacaoService
    ) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.enfermeiroRepository = enfermeiroRepository;
        this.authenticationService = authenticationService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public Consulta registrar(RegistrarConsultaDTO dados) {
        authenticationService.validaPerfil(List.of(PerfilEnum.ENFERMEIRO));
        obrigatorio(dados, "Os dados da consulta são obrigatórios.");
        LocalDateTime dataHora = parseDataHora(obrigatorio(dados.dataHoraMarcada(), "dataHoraMarcada"));
        validarDataFutura(dataHora);

        Paciente paciente = pacienteRepository.findByCpf(obrigatorio(dados.cpfPaciente(), "cpfPaciente"))
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado."));
        Medico medico = medicoRepository.findByCrm(obrigatorio(dados.crmMedico(), "crmMedico"))
                .orElseThrow(() -> new EntityNotFoundException("Médico não encontrado."));
        Enfermeiro enfermeiro = enfermeiroRepository.findByCoren(obrigatorio(dados.corenEnfermeiro(), "corenEnfermeiro"))
                .orElseThrow(() -> new EntityNotFoundException("Enfermeiro não encontrado."));
        validarConflitos(paciente.getCpf(), medico.getCrm(), enfermeiro.getCoren(), dataHora, null);

        Consulta consulta = new Consulta(
                paciente,
                medico,
                enfermeiro,
                dataHora,
                obrigatorio(dados.descricao(), "descricao")
        );
        var consultaSalva = consultaRepository.save(consulta);

        notificacaoService.enviarNotificacaoConsulta(consultaSalva, "criada");

        return consultaSalva;
    }

    @Transactional
    public Consulta editar(EditarConsultaDTO dados) {
        authenticationService.validaPerfil(List.of(PerfilEnum.MEDICO));
        obrigatorio(dados, "Os dados para editar a consulta são obrigatórios.");
        long id = parseId(obrigatorio(dados.idConsulta(), "idConsulta"));
        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada."));

        LocalDateTime dataHora = dados.dataHoraMarcada() == null || dados.dataHoraMarcada().isBlank()
                ? consulta.getDataHoraMarcada()
                : parseDataHora(dados.dataHoraMarcada());
        validarDataFutura(dataHora);
        validarConflitos(
                consulta.getPaciente().getCpf(),
                consulta.getMedico().getCrm(),
                consulta.getEnfermeiro().getCoren(),
                dataHora,
                id
        );

        consulta.atualizar(
                dataHora,
                dados.descricao() == null || dados.descricao().isBlank()
                        ? consulta.getDescricao()
                        : obrigatorio(dados.descricao(), "descricao"),
                valorOuExistente(dados.prescricaoMedica(), consulta.getPrescricaoMedica()),
                valorOuExistente(dados.observacao(), consulta.getObservacao())
        );
        var consultaSalva = consultaRepository.save(consulta);

        notificacaoService.enviarNotificacaoConsulta(consultaSalva, "editada");

        return consultaSalva;
    }

    public Consulta buscarPorId(String idConsulta) {
        authenticationService.validaPerfil(List.of(PerfilEnum.MEDICO, PerfilEnum.ENFERMEIRO));
        long id = parseId(obrigatorio(idConsulta, "idConsulta"));
        return consultaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada."));
    }

    public List<Consulta> buscarTodas() {
        var usuarioLogado = authenticationService.getAuthentication();
        if (usuarioLogado.getPerfil() == PerfilEnum.PACIENTE) {
            return consultaRepository.findByPacienteEmail(usuarioLogado.getEmail());
        }
        return consultaRepository.findAll();
    }

    private void validarConflitos(String cpf, String crm, String coren, LocalDateTime dataHora, Long ignorarId) {
        boolean conflito = ignorarId == null
                ? consultaRepository.existsByPacienteCpfAndDataHoraMarcada(cpf, dataHora)
                    || consultaRepository.existsByMedicoCrmAndDataHoraMarcada(crm, dataHora)
                    || consultaRepository.existsByEnfermeiroCorenAndDataHoraMarcada(coren, dataHora)
                : consultaRepository.existsByPacienteCpfAndDataHoraMarcadaAndIdNot(cpf, dataHora, ignorarId)
                    || consultaRepository.existsByMedicoCrmAndDataHoraMarcadaAndIdNot(crm, dataHora, ignorarId)
                    || consultaRepository.existsByEnfermeiroCorenAndDataHoraMarcadaAndIdNot(coren, dataHora, ignorarId);
        if (conflito) {
            throw new IllegalArgumentException("Já existe uma consulta nesse horário para o paciente ou profissional.");
        }
    }

    private long parseId(String valor) {
        try {
            return Long.parseLong(valor);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("idConsulta deve ser um número válido.", exception);
        }
    }

    private String valorOuExistente(String novoValor, String valorAtual) {
        return novoValor == null ? valorAtual : novoValor.trim();
    }
}

