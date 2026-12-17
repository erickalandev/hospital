package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.EnfermeiroDTO;
import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.persistence.entity.Enfermeiro;
import com.tech.fiap.agendamento.persistence.repository.EnfermeiroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnfermeiroServiceTest {

    @Mock
    private EnfermeiroRepository enfermeiroRepository;
    @InjectMocks
    private EnfermeiroService service;

    @Test
    void criarDevePersistirEnfermeiroAtivoComSenhaHash() {
        EnfermeiroDTO dto = new EnfermeiroDTO("João", "11988888888", "joao@example.com", "COREN-1", "Geral", "senha");
        when(enfermeiroRepository.existsByCorenOrEmail("COREN-1", "joao@example.com")).thenReturn(false);
        when(enfermeiroRepository.save(any(Enfermeiro.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Enfermeiro resultado = service.criar(dto);

        assertEquals("João", resultado.getNome());
        assertEquals("joao@example.com", resultado.getEmail());
        assertEquals("11988888888", resultado.getContato());
        assertEquals("COREN-1", resultado.getCoren());
        assertEquals("Geral", resultado.getSetor());
        assertEquals(PerfilEnum.ENFERMEIRO, resultado.getPerfil());
        assertTrue(resultado.isAtivo());
        assertNotEquals("senha", resultado.getSenha());
        verify(enfermeiroRepository).save(any(Enfermeiro.class));
    }

    @Test
    void criarDeveRejeitarCorenOuEmailDuplicado() {
        EnfermeiroDTO dto = new EnfermeiroDTO("João", "11988888888", "joao@example.com", "COREN-1", "Geral", "senha");
        when(enfermeiroRepository.existsByCorenOrEmail("COREN-1", "joao@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.criar(dto));
    }

    @Test
    void criarDeveEncapsularFalhaDoRepositorio() {
        EnfermeiroDTO dto = new EnfermeiroDTO("João", "11988888888", "joao@example.com", "COREN-1", "Geral", "senha");
        when(enfermeiroRepository.existsByCorenOrEmail("COREN-1", "joao@example.com")).thenReturn(false);
        when(enfermeiroRepository.save(any(Enfermeiro.class))).thenThrow(new IllegalStateException("banco indisponível"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.criar(dto));

        assertEquals("Erro ao criar o enfermeiro: banco indisponível", exception.getMessage());
        org.junit.jupiter.api.Assertions.assertInstanceOf(IllegalStateException.class, exception.getCause());
    }
}


