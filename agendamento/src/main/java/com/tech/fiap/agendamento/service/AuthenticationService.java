package com.tech.fiap.agendamento.service;

import com.tech.fiap.agendamento.enums.PerfilEnum;
import com.tech.fiap.agendamento.persistence.entity.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class AuthenticationService {

    public Usuario getAuthentication() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (Objects.isNull(authentication)) {
            throw new SecurityException("Usuário não autenticado.");
        }
        return ((com.tech.fiap.agendamento.persistence.entity.UsuarioAutenticado)
                Objects.requireNonNull(authentication.getPrincipal()))
                .usuario();
    }

    public void validaPerfil(List<PerfilEnum> perfis) {
        PerfilEnum perfil = getAuthentication().getPerfil();
        if (!perfis.contains(perfil)) {
            throw new SecurityException("Usuário não autorizado.");
        }
    }
}
