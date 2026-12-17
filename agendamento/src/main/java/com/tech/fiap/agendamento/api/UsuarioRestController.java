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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
public class UsuarioRestController {

    private final MedicoService medicoService;
    private final EnfermeiroService enfermeiroService;
    private final PacienteService pacienteService;

    public UsuarioRestController(
            MedicoService medicoService,
            EnfermeiroService enfermeiroService,
            PacienteService pacienteService
    ) {
        this.medicoService = medicoService;
        this.enfermeiroService = enfermeiroService;
        this.pacienteService = pacienteService;
    }

    @PostMapping("/cadastro-medico")
    public Medico cadastrarMedico(@RequestBody MedicoDTO medico) {
        return medicoService.criar(medico);
    }

    @PostMapping("/cadastro-enfermeiro")
    public Enfermeiro cadastrarEnfermeiro(@RequestBody EnfermeiroDTO enfermeiro) {
        return enfermeiroService.criar(enfermeiro);
    }

    @PostMapping("/cadastro-paciente")
    public Paciente cadastrarPaciente(@RequestBody PacienteDTO paciente) {
        return pacienteService.criar(paciente);
    }
}
