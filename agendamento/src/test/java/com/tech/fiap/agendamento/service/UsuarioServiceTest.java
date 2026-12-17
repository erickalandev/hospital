package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.entity.UsuarioAutenticado;
import com.tech.fiap.agendamento.persistence.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @InjectMocks
    private UsuarioService service;

    @Test
    void loadUserByUsernameDeveRetornarUsuarioAutenticadoEncontrado() {
        Medico medico = new Medico("Dra. Ana", "ana@example.com", "11999999999", "senha", true, "CRM-123", "Clínica");
        when(usuarioRepository.findByEmail(medico.getEmail())).thenReturn(Optional.of(medico));

        var userDetails = service.loadUserByUsername(medico.getEmail());

        UsuarioAutenticado autenticado = assertInstanceOf(UsuarioAutenticado.class, userDetails);
        assertSame(medico, autenticado.usuario());
        assertEquals(medico.getEmail(), userDetails.getUsername());
        assertEquals(medico.getSenha(), userDetails.getPassword());
        assertEquals("MEDICO", userDetails.getAuthorities().iterator().next().getAuthority());
        verify(usuarioRepository).findByEmail(medico.getEmail());
    }

    @Test
    void loadUserByUsernameDeveLancarExcecaoQuandoEmailNaoExiste() {
        when(usuarioRepository.findByEmail("ausente@example.com")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("ausente@example.com")
        );

        assertEquals("usuario nao encontrado", exception.getMessage());
    }
}

