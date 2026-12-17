package com.tech.fiap.agendamento.api;

import com.tech.fiap.agendamento.dto.EditarConsultaDTO;
import com.tech.fiap.agendamento.dto.RegistrarConsultaDTO;
import com.tech.fiap.agendamento.persistence.entity.Consulta;
import com.tech.fiap.agendamento.service.ConsultaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultaGraphqlControllerTest {

    @Mock
    private ConsultaService consultaService;

    @InjectMocks
    private ConsultaGraphqlController controller;

    @Test
    void buscarConsultaPorIdDeveDelegarAoServicoERetornarConsulta() {
        String id = "42";
        Consulta consulta = new Consulta(null, null, null, null, "Consulta");
        when(consultaService.buscarPorId(id)).thenReturn(consulta);

        Consulta resultado = controller.buscarConsultaPorId(id);

        assertSame(consulta, resultado);
        verify(consultaService).buscarPorId(id);
    }

    @Test
    void buscarTodasConsultasDeveDelegarAoServicoERetornarLista() {
        List<Consulta> consultas = List.of(
                new Consulta(null, null, null, null, "Consulta 1"),
                new Consulta(null, null, null, null, "Consulta 2")
        );
        when(consultaService.buscarTodas()).thenReturn(consultas);

        List<Consulta> resultado = controller.buscarTodasConsultas();

        assertEquals(consultas, resultado);
        verify(consultaService).buscarTodas();
    }

    @Test
    void registrarConsultaDeveDelegarAoServicoERetornarConsultaCriada() {
        RegistrarConsultaDTO dto = new RegistrarConsultaDTO("12345678901", "CRM-1", "COREN-1", "2026-12-20T10:00:00", "Rotina");
        Consulta consulta = new Consulta(null, null, null, null, "Rotina");
        when(consultaService.registrar(dto)).thenReturn(consulta);

        Consulta resultado = controller.registrarConsulta(dto);

        assertSame(consulta, resultado);
        verify(consultaService).registrar(dto);
    }

    @Test
    void editarConsultaDeveDelegarAoServicoERetornarConsultaEditada() {
        EditarConsultaDTO dto = new EditarConsultaDTO("42", "2026-12-20T11:00:00", "Retorno", "Prescrição", "Observação");
        Consulta consulta = new Consulta(null, null, null, null, "Retorno");
        when(consultaService.editar(dto)).thenReturn(consulta);

        Consulta resultado = controller.editarConsulta(dto);

        assertSame(consulta, resultado);
        verify(consultaService).editar(dto);
    }
}

