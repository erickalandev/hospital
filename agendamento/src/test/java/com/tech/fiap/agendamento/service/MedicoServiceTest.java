package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.dto.MedicoDTO;
import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.repository.MedicoRepository;
import jakarta.persistence.EntityExistsException;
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
class MedicoServiceTest {

    @Mock
    private MedicoRepository medicoRepository;
    @InjectMocks
    private MedicoService service;

    @Test
    void criarDevePersistirMedicoAtivoComSenhaHash() {
        MedicoDTO dto = new MedicoDTO("Dra. Ana", "ana@example.com", "11999999999", "CRM-1", "Clínica", "senha");
        when(medicoRepository.existsByCrmOrEmail("CRM-1", "ana@example.com")).thenReturn(false);
        when(medicoRepository.save(any(Medico.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Medico resultado = service.criar(dto);

        assertEquals("Dra. Ana", resultado.getNome());
        assertEquals("ana@example.com", resultado.getEmail());
        assertEquals("11999999999", resultado.getContato());
        assertEquals("CRM-1", resultado.getCrm());
        assertEquals("Clínica", resultado.getEspecialidade());
        assertEquals(PerfilEnum.MEDICO, resultado.getPerfil());
        assertTrue(resultado.isAtivo());
        assertNotEquals("senha", resultado.getSenha());
        verify(medicoRepository).save(any(Medico.class));
    }

    @Test
    void criarDeveRejeitarCrmOuEmailDuplicado() {
        MedicoDTO dto = new MedicoDTO("Dra. Ana", "ana@example.com", "11999999999", "CRM-1", "Clínica", "senha");
        when(medicoRepository.existsByCrmOrEmail("CRM-1", "ana@example.com")).thenReturn(true);

        assertThrows(EntityExistsException.class, () -> service.criar(dto));
    }

    @Test
    void criarDeveEncapsularFalhaDoRepositorio() {
        MedicoDTO dto = new MedicoDTO("Dra. Ana", "ana@example.com", "11999999999", "CRM-1", "Clínica", "senha");
        when(medicoRepository.existsByCrmOrEmail("CRM-1", "ana@example.com")).thenReturn(false);
        when(medicoRepository.save(any(Medico.class))).thenThrow(new IllegalStateException("banco indisponível"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.criar(dto));

        assertEquals("Erro ao criar o medico: banco indisponível", exception.getMessage());
        org.junit.jupiter.api.Assertions.assertInstanceOf(IllegalStateException.class, exception.getCause());
    }
}


