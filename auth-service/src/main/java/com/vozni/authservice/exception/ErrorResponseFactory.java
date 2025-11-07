package com.vozni.authservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;


@Component
public class ErrorResponseFactory {

    @Value("${custom.service-name:auth-service}")
    private String serviceName;
    public record ErrorResponse(
            int status,
            String error,
            String message,
            String field,
            String path,
            String serviceName
    ) {}


    public ErrorResponse create(int status, String message, String field, HttpServletRequest request) {
        return new ErrorResponse(
                status,
                HttpStatus.valueOf(status).getReasonPhrase(),
                message,
                field,
                request.getRequestURI(),
                serviceName
        );
    }
}
