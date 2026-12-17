package com.tech.fiap.agendamento.exception;

import graphql.GraphQLError;
import graphql.execution.ExecutionStepInfo;
import graphql.execution.ResultPath;
import graphql.language.Field;
import graphql.language.SourceLocation;
import graphql.schema.DataFetchingEnvironment;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.graphql.execution.ErrorType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GraphqlExceptionResolverTest {

    private final TestableGraphqlExceptionResolver resolver = new TestableGraphqlExceptionResolver();
    private DataFetchingEnvironment environment;

    @BeforeEach
    void setUp() {
        environment = mock(DataFetchingEnvironment.class);
        ExecutionStepInfo executionStepInfo = mock(ExecutionStepInfo.class);
        Field field = mock(Field.class);
        ResultPath path = ResultPath.rootPath().segment("consultas").segment(2);
        SourceLocation location = new SourceLocation(4, 8);

        when(environment.getExecutionStepInfo()).thenReturn(executionStepInfo);
        when(executionStepInfo.getPath()).thenReturn(path);
        when(environment.getField()).thenReturn(field);
        when(field.getSourceLocation()).thenReturn(location);
    }

    @Test
    void deveResolverTokenExpiradoComoForbidden() {
        assertError(new TokenExpiradoException("Token expirado"), ErrorType.FORBIDDEN);
    }

    @Test
    void deveResolverArgumentoInvalidoEEntidadeExistenteComoBadRequest() {
        assertError(new IllegalArgumentException("Argumento inválido"), ErrorType.BAD_REQUEST);
        assertError(new EntityExistsException("Entidade existente"), ErrorType.BAD_REQUEST);
    }

    @Test
    void deveResolverEntidadeNaoEncontradaComoNotFound() {
        assertError(new EntityNotFoundException("Não encontrado"), ErrorType.NOT_FOUND);
    }

    @Test
    void deveResolverFalhaDeSegurancaComoUnauthorized() {
        assertError(new SecurityException("Acesso negado"), ErrorType.UNAUTHORIZED);
    }

    @Test
    void deveResolverExcecaoNaoMapeadaComoInternalError() {
        assertError(new IllegalStateException("Falha inesperada"), ErrorType.INTERNAL_ERROR);
    }

    @Test
    void devePreservarMensagemCaminhoELocalizacaoNoErroGraphql() {
        GraphQLError error = resolver.resolve(new IllegalArgumentException("Dados inválidos"), environment);

        assertEquals("Dados inválidos", error.getMessage());
        assertEquals(java.util.List.of("consultas", 2), error.getPath());
        assertEquals(4, error.getLocations().get(0).getLine());
        assertEquals(8, error.getLocations().get(0).getColumn());
    }

    private void assertError(Throwable exception, ErrorType expectedType) {
        GraphQLError error = resolver.resolve(exception, environment);

        assertEquals(expectedType, error.getErrorType());
        assertEquals(exception.getMessage(), error.getMessage());
    }

    private static class TestableGraphqlExceptionResolver extends GraphqlExceptionResolver {
        GraphQLError resolve(Throwable exception, DataFetchingEnvironment environment) {
            return resolveToSingleError(exception, environment);
        }
    }
}


