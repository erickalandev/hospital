package com.tech.fiap.agendamento.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GraphqlExceptionResolver extends DataFetcherExceptionResolverAdapter {

    private final Map<Class<? extends Throwable>, ErrorType> errorTypes =
            Map.of(
                    TokenExpiradoException.class, ErrorType.FORBIDDEN,
                    IllegalArgumentException.class, ErrorType.BAD_REQUEST,
                    EntityExistsException.class, ErrorType.BAD_REQUEST,
                    EntityNotFoundException.class, ErrorType.NOT_FOUND,
                    SecurityException.class, ErrorType.UNAUTHORIZED
            );

    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        ErrorType errorType = resolveErrorType(ex);

        return GraphqlErrorBuilder.newError()
                .errorType(errorType)
                .message(ex.getMessage())
                .path(env.getExecutionStepInfo().getPath())
                .location(env.getField().getSourceLocation())
                .build();
    }

    private ErrorType resolveErrorType(Throwable ex) {
        return errorTypes.entrySet().stream()
                .filter(entry -> entry.getKey().isInstance(ex))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(ErrorType.INTERNAL_ERROR);
    }
}
