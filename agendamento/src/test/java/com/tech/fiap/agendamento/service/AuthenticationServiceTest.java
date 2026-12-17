package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.persistence.entity.Medico;
import com.tech.fiap.agendamento.persistence.entity.UsuarioAutenticado;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthenticationServiceTest {

    private final AuthenticationService service = new AuthenticationService();

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getAuthenticationDeveLancarExcecaoQuandoNaoHaUsuarioAutenticado() {
        SecurityContextHolder.clearContext();

        SecurityException exception = assertThrows(SecurityException.class, service::getAuthentication);

        org.junit.jupiter.api.Assertions.assertEquals("Usuário não autenticado.", exception.getMessage());
    }

    @Test
    void getAuthenticationDeveRetornarUsuarioDoPrincipalAutenticado() {
        Medico medico = criarMedico();
        autenticar(medico);

        assertSame(medico, service.getAuthentication());
    }

    @Test
    void validaPerfilDeveAceitarPerfilIncluidoNaLista() {
        autenticar(criarMedico());

        service.validaPerfil(List.of(PerfilEnum.MEDICO));
    }

    @Test
    void validaPerfilDeveRejeitarPerfilAusenteDaLista() {
        autenticar(criarMedico());

        SecurityException exception = assertThrows(
                SecurityException.class,
                () -> service.validaPerfil(List.of(PerfilEnum.PACIENTE))
        );

        org.junit.jupiter.api.Assertions.assertEquals("Usuário não autorizado.", exception.getMessage());
    }

    private void autenticar(Medico medico) {
        UsuarioAutenticado principal = new UsuarioAutenticado(medico);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }

    private Medico criarMedico() {
        return new Medico("Dra. Ana", "ana@example.com", "11999999999", "senha", true, "CRM-123", "Clínica");
    }
}

