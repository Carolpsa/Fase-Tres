package br.com.fiap.fasetres.exception;

import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;

@ControllerAdvice
public class GraphQlErrosHandler {

    @GraphQlExceptionHandler
    public GraphQLError tratar(GraphqlErrorBuilder<?> builder, IllegalArgumentException ex) {
        return builder.errorType(ErrorType.BAD_REQUEST).message(ex.getMessage()).build();
    }
}
