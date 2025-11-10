package com.vozni.userservice.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
@AllArgsConstructor
public class GlobalExceptionHandler {

    // =================== PATH NOT FOUND ===================
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoHandlerFound(NoResourceFoundException e) {
        return "Path not found";
    }


    // =================== ACCESS DENIED ===================
    @ExceptionHandler(AuthorizationDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AuthorizationDeniedException e) {
        return "Access Denied";
    }

    // =================== RESOURCE NOT FOUND ===================
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException e) {
        return e.getMessage();
    }

    // =================== VALIDATION / BAD REQUEST ===================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInvalidRequest(MethodArgumentNotValidException e) {
        if (e.getFieldError() != null) {
            return e.getFieldError().getField() + ": " + e.getFieldError().getDefaultMessage();
        }
        return e.getMessage();
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleConstraintViolation(ConstraintViolationException e) {
        StringBuilder message = new StringBuilder();
        e.getConstraintViolations().forEach(cv ->
                message.append(cv.getPropertyPath()).append(": ").append(cv.getMessage()).append("; ")
        );
        return message.toString();
    }

    // =================== DATA ACCESS ===================
    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleDataAccess(DataAccessException e) {
        if (e instanceof DataIntegrityViolationException &&
                e.getCause() != null && e.getCause().getMessage() != null &&
                e.getCause().getMessage().toLowerCase().contains("duplicate key")) {
            return "Duplicate key error";
        }
        return "Database error";
    }

    // =================== CATCH-ALL ===================
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleAll(Exception e) {
        e.printStackTrace();
        return "Internal error!";
    }
}
