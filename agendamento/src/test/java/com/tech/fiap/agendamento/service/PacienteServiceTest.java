package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.PacienteDTO;
import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.persistence.entity.Paciente;
import com.tech.fiap.agendamento.persistence.repository.PacienteRepository;
import jakarta.persistence.EntityExistsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;
    @InjectMocks
    private PacienteService service;

    @Test
    void criarDevePersistirPacienteComEnderecoEsenhaHash() {
        PacienteDTO.EnderecoDTO endereco = new PacienteDTO.EnderecoDTO(
                "Rua A", "São Paulo", "SP", "01000-000", "10", "Apto 2");
        PacienteDTO dto = new PacienteDTO(
                "Ana", "ana@example.com", "11999999999", "12345678901", "senha", endereco);
        when(pacienteRepository.existsByCpfOrEmail("12345678901", "ana@example.com")).thenReturn(false);
        when(pacienteRepository.save(any(Paciente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Paciente resultado = service.criar(dto);

        assertEquals("Ana", resultado.getNome());
        assertEquals("ana@example.com", resultado.getEmail());
        assertEquals("11999999999", resultado.getContato());
        assertEquals("12345678901", resultado.getCpf());
        assertEquals(PerfilEnum.PACIENTE, resultado.getPerfil());
        assertTrue(resultado.isAtivo());
        assertNotEquals("senha", resultado.getSenha());
        assertNotNull(resultado.getEndereco());
        assertEquals("Rua A", resultado.getEndereco().getRua());
        assertEquals("São Paulo", resultado.getEndereco().getCidade());
        assertEquals("SP", resultado.getEndereco().getEstado());
        assertEquals("01000-000", resultado.getEndereco().getCep());
        assertEquals("10", resultado.getEndereco().getNumero());
        assertEquals("Apto 2", resultado.getEndereco().getComplemento());
        verify(pacienteRepository).save(any(Paciente.class));
    }

    @Test
    void criarDeveRejeitarCpfOuEmailDuplicado() {
        PacienteDTO.EnderecoDTO endereco = new PacienteDTO.EnderecoDTO(
                "Rua A", "São Paulo", "SP", "01000-000", "10", null);
        PacienteDTO dto = new PacienteDTO(
                "Ana", "ana@example.com", "11999999999", "12345678901", "senha", endereco);
        when(pacienteRepository.existsByCpfOrEmail("12345678901", "ana@example.com")).thenReturn(true);

        assertThrows(EntityExistsException.class, () -> service.criar(dto));
    }

    @Test
    void criarDeveRejeitarEnderecoAusente() {
        PacienteDTO dto = new PacienteDTO(
                "Ana", "ana@example.com", "11999999999", "12345678901", "senha", null);

        assertThrows(IllegalArgumentException.class, () -> service.criar(dto));
    }

    @Test
    void criarDeveEncapsularFalhaDoRepositorio() {
        PacienteDTO.EnderecoDTO endereco = new PacienteDTO.EnderecoDTO(
                "Rua A", "São Paulo", "SP", "01000-000", "10", null);
        PacienteDTO dto = new PacienteDTO(
                "Ana", "ana@example.com", "11999999999", "12345678901", "senha", endereco);
        when(pacienteRepository.existsByCpfOrEmail("12345678901", "ana@example.com")).thenReturn(false);
        when(pacienteRepository.save(any(Paciente.class))).thenThrow(new IllegalStateException("banco indisponível"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.criar(dto));

        assertEquals("Erro ao criar o paciente: banco indisponível", exception.getMessage());
        org.junit.jupiter.api.Assertions.assertInstanceOf(IllegalStateException.class, exception.getCause());
    }
}


