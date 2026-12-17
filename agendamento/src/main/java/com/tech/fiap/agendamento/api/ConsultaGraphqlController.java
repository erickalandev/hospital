package com.tech.fiap.agendamento.api;

import com.tech.fiap.agendamento.dto.EditarConsultaDTO;
import com.tech.fiap.agendamento.dto.RegistrarConsultaDTO;
import com.tech.fiap.agendamento.persistence.entity.Consulta;
import com.tech.fiap.agendamento.service.ConsultaService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class ConsultaGraphqlController {
    private final ConsultaService consultaService;

    public ConsultaGraphqlController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @QueryMapping
    public Consulta buscarConsultaPorId(@Argument String idConsulta) {
        return consultaService.buscarPorId(idConsulta);
    }

    @QueryMapping
    public List<Consulta> buscarTodasConsultas() {
        return consultaService.buscarTodas();
    }

    @MutationMapping
    public Consulta registrarConsulta(@Argument("consulta") RegistrarConsultaDTO consulta) {
        return consultaService.registrar(consulta);
    }

    @MutationMapping
    public Consulta editarConsulta(@Argument("consulta") EditarConsultaDTO consulta) {
        return consultaService.editar(consulta);
    }
}
