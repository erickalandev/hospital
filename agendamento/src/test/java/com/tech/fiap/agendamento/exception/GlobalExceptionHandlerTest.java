package com.tech.fiap.agendamento.exception;

import jakarta.persistence.EntityExistsException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleTokenExpiradoDeveRetornarDetalhesEStatusUnauthorized() throws NoSuchMethodException {
        TokenExpiradoException exception = new TokenExpiradoException("Credencial vencida");

        assertEquals(Map.of("erro", "Token expirado", "detalhe", "Credencial vencida"),
                handler.handleTokenExpiradoException(exception));
        assertStatus("handleTokenExpiradoException", TokenExpiradoException.class, HttpStatus.UNAUTHORIZED);
    }

    @Test
    void handleIllegalArgumentDeveRetornarMensagemEStatusUnprocessableContent() throws NoSuchMethodException {
        IllegalArgumentException exception = new IllegalArgumentException("Campo inválido");

        assertEquals(Map.of("erro", "Argumento inválido", "mensagem", "Campo inválido"),
                handler.handleIllegalArgumentException(exception));
        assertStatus("handleIllegalArgumentException", IllegalArgumentException.class, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void handleEntityExistsDeveRetornarMensagemEStatusConflict() throws NoSuchMethodException {
        EntityExistsException exception = new EntityExistsException("Usuário já cadastrado");

        assertEquals(Map.of("erro", "Entidade já existe", "mensagem", "Usuário já cadastrado"),
                handler.handleEntityExistsException(exception));
        assertStatus("handleEntityExistsException", EntityExistsException.class, HttpStatus.CONFLICT);
    }

    @Test
    void handleMediaTypeDeveRetornarDetalheEStatusUnsupportedMediaType() throws NoSuchMethodException {
        HttpMediaTypeNotSupportedException exception = mock(HttpMediaTypeNotSupportedException.class);
        when(exception.getMessage()).thenReturn("Content-Type text/plain não suportado");

        assertEquals(Map.of(
                        "erro", "Content-Type não suportado",
                        "detalhe", "Use application/json",
                        "messagem", "Content-Type text/plain não suportado"),
                handler.handleMediaType(exception));
        assertStatus("handleMediaType", HttpMediaTypeNotSupportedException.class, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    void handleBodyDeveRetornarOrientacaoEStatusBadRequest() throws NoSuchMethodException {
        HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);
        when(exception.getMessage()).thenReturn("JSON inválido");

        assertEquals(Map.of(
                        "erro", "JSON inválido ou campo obrigatório incorreto",
                        "detalhe", "Verifique se o JSON está correto e se todos os campos obrigatórios estão presentes",
                        "messagem", "JSON inválido"),
                handler.handleBody(exception));
        assertStatus("handleBody", HttpMessageNotReadableException.class, HttpStatus.BAD_REQUEST);
    }

    @Test
    void handleRuntimeExceptionDeveRetornarMensagemEStatusBadRequest() throws NoSuchMethodException {
        RuntimeException exception = new RuntimeException("Falha na operação");

        assertEquals(Map.of("erro", "Erro durante a execucao", "mensagem", "Falha na operação"),
                handler.handleRuntimeException(exception));
        assertStatus("handleRuntimeException", RuntimeException.class, HttpStatus.BAD_REQUEST);
    }

    @Test
    void handleExceptionDeveRetornarMensagemEStatusInternalServerError() throws NoSuchMethodException {
        Exception exception = new Exception("Falha inesperada");

        assertEquals(Map.of("erro", "Erro interno do servidor", "mensagem", "Falha inesperada"),
                handler.handleException(exception));
        assertStatus("handleException", Exception.class, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private void assertStatus(String methodName, Class<? extends Exception> exceptionType, HttpStatus expectedStatus)
            throws NoSuchMethodException {
        ResponseStatus responseStatus = GlobalExceptionHandler.class
                .getMethod(methodName, exceptionType)
                .getAnnotation(ResponseStatus.class);

        assertNotNull(responseStatus);
        assertEquals(expectedStatus, responseStatus.value());
    }
}

