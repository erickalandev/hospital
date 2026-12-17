package com.tech.fiap.agendamento.exception;

import jakarta.persistence.EntityExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TokenExpiradoException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ResponseBody
    public Map<String, String> handleTokenExpiradoException(TokenExpiradoException ex) {
        return Map.of("erro", "Token expirado", "detalhe", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    @ResponseBody
    public Map<String, String> handleIllegalArgumentException(IllegalArgumentException ex) {
        return Map.of("erro", "Argumento inválido", "mensagem", ex.getMessage());
    }

    @ExceptionHandler(EntityExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    @ResponseBody
    public Map<String, String> handleEntityExistsException(EntityExistsException ex) {
        return Map.of("erro", "Entidade já existe", "mensagem", ex.getMessage());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    @ResponseBody
    public Map<String, String> handleMediaType(HttpMediaTypeNotSupportedException exception) {
        return Map.of(
                "erro", "Content-Type não suportado",
                "detalhe", "Use application/json",
                "messagem", exception.getMessage()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, String> handleBody(
            HttpMessageNotReadableException exception) {
        return Map.of("erro", "JSON inválido ou campo obrigatório incorreto",
                "detalhe", "Verifique se o JSON está correto e se todos os campos obrigatórios estão presentes",
                "messagem", exception.getMessage()
        );
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, String> handleRuntimeException(RuntimeException ex) {
        return Map.of("erro", "Erro durante a execucao", "mensagem", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ResponseBody
    public Map<String, String> handleException(Exception ex) {
        return Map.of("erro", "Erro interno do servidor", "mensagem", ex.getMessage());
    }
}
