package com.tech.fiap.agendamento.exception;

public class TokenExpiradoException extends RuntimeException {
    public TokenExpiradoException(String mensagem) {
        super(mensagem);
    }
}
