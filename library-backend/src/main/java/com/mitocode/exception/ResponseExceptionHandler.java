package com.mitocode.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ResponseExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CustomErrorTemplate> handleDefaultExceptions(Exception ex, WebRequest request){
        CustomErrorTemplate error = new CustomErrorTemplate(LocalDateTime.now(), ex.getMessage(), request.getDescription(false));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(ModelNotFoundException.class)
    public ResponseEntity<CustomErrorTemplate> handleModelNotFoundException(ModelNotFoundException ex, WebRequest request){
        CustomErrorTemplate error = new CustomErrorTemplate(LocalDateTime.now(), ex.getMessage(), request.getDescription(false));

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CustomErrorTemplate> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, WebRequest request){
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));

        CustomErrorTemplate error = new CustomErrorTemplate(LocalDateTime.now(), msg, request.getDescription(false));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // ISBN o DNI duplicado, FK inexistente o categoria/cliente/libro en uso: error del cliente. La transaccion ya fue revertida
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<CustomErrorTemplate> handleDataIntegrityViolationException(DataIntegrityViolationException ex, WebRequest request){
        CustomErrorTemplate error = new CustomErrorTemplate(LocalDateTime.now(), "DATA INTEGRITY VIOLATION: " + ex.getMostSpecificCause().getMessage(), request.getDescription(false));

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // Ruta que no existe: 404 en lugar de 500
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<CustomErrorTemplate> handleNoResourceFoundException(NoResourceFoundException ex, WebRequest request){
        CustomErrorTemplate error = new CustomErrorTemplate(LocalDateTime.now(), ex.getMessage(), request.getDescription(false));

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Libro repetido, sin id o no disponible, cuerpo JSON ilegible, id no numerico o falta un parametro: error del cliente
    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<CustomErrorTemplate> handleBadRequest(Exception ex, WebRequest request){
        CustomErrorTemplate error = new CustomErrorTemplate(LocalDateTime.now(), ex.getMessage(), request.getDescription(false));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // Fecha con formato invalido en /v1/reservations/search/dates (ej. sin la parte de hora): 400 en lugar de 500
    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<CustomErrorTemplate> handleDateTimeParseException(DateTimeParseException ex, WebRequest request){
        CustomErrorTemplate error = new CustomErrorTemplate(LocalDateTime.now(), ex.getMessage(), request.getDescription(false));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
