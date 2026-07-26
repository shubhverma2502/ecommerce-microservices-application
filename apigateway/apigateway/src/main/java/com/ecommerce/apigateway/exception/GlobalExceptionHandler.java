package com.ecommerce.apigateway.exception;

import com.ecommerce.apigateway.payload.ErrorResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import com.fasterxml.jackson.databind.ObjectMapper;

@Component
@Order(-1)
public class GlobalExceptionHandler
        implements org.springframework.web.server.WebExceptionHandler {


    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(
            ServerWebExchange exchange,
            Throwable ex) {

        ex.printStackTrace();

        HttpStatus status;
        String message;


        if (ex instanceof MissingTokenException) {

            status = HttpStatus.UNAUTHORIZED;
            message = ex.getMessage();

        } else if (ex instanceof InvalidJwtException) {

            status = HttpStatus.UNAUTHORIZED;
            message = ex.getMessage();

        } else {

            status = HttpStatus.INTERNAL_SERVER_ERROR;
            message = ex.getMessage();
        }


        ErrorResponse response =
                new ErrorResponse(
                        java.time.LocalDateTime.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        message,
                        exchange.getRequest()
                                .getPath()
                                .value()
                );


        exchange.getResponse()
                .setStatusCode(status);


        exchange.getResponse()
                .getHeaders()
                .setContentType(
                        MediaType.APPLICATION_JSON
                );


        try {

            byte[] bytes =
                    objectMapper.writeValueAsBytes(response);


            return exchange.getResponse()
                    .writeWith(
                            Mono.just(
                                    exchange.getResponse()
                                            .bufferFactory()
                                            .wrap(bytes)
                            )
                    );


        } catch (Exception e) {

            return Mono.error(e);
        }
    }
}