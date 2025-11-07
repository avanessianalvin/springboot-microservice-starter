package com.vozni.authservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.vozni.authservice.exception.ErrorResponseFactory.*;

import io.jsonwebtoken.JwtException;

@RestControllerAdvice
@AllArgsConstructor
public class GlobalExceptionHandler {

    private final ErrorResponseFactory errorResponseFactory;

    // =================== AUTH / SECURITY ===================
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException e, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponseFactory.create(HttpStatus.UNAUTHORIZED.value(),
                        "Authentication failed: " + e.getMessage(), null, request));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(errorResponseFactory.create(HttpStatus.FORBIDDEN.value(),
                        "Access denied: " + e.getMessage(), null, request));
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ErrorResponse> handleJwtException(JwtException e, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponseFactory.create(HttpStatus.UNAUTHORIZED.value(),
                        "JWT error: " + e.getMessage(), null, request));
    }

    // =================== RESOURCE NOT FOUND ===================
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(UserNotFoundException e, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorResponseFactory.create(HttpStatus.NOT_FOUND.value(), e.getMessage(), null, request));
    }

    // =================== VALIDATION / BAD REQUEST ===================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(MethodArgumentNotValidException e, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponseFactory.create(HttpStatus.BAD_REQUEST.value(), e.getMessage(), e.getFieldError().getField(), request));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException e, HttpServletRequest request) {
        StringBuilder message = new StringBuilder();
        e.getConstraintViolations().forEach(cv ->
                message.append(cv.getPropertyPath()).append(": ").append(cv.getMessage()).append("; ")
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponseFactory.create(HttpStatus.BAD_REQUEST.value(), message.toString(), null, request));
    }


    // =================== CONFLICT / DUPLICATE ===================
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUserExists(UserAlreadyExistsException e, HttpServletRequest request) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(errorResponseFactory.create(HttpStatus.CONFLICT.value(), e.getMessage(), "username", request));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccess(DataAccessException e, HttpServletRequest request) {
        String message = "Database error";

        if (e instanceof DataIntegrityViolationException &&
                e.getCause() != null && e.getCause().getMessage() != null &&
                e.getCause().getMessage().toLowerCase().contains("duplicate key")) {
            message = "Duplicate key error";
        }

        e.printStackTrace();

        ErrorResponse errorResponse = errorResponseFactory.create(HttpStatus.CONFLICT.value(), message, null, request);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    // =================== CATCH-ALL ===================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAll(Exception e, HttpServletRequest request) {
        e.printStackTrace();
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponseFactory.create(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal error", null, request));
    }
}
