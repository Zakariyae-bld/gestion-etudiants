package com.universite.gestion.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> doublon() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("message", "Cet email est d\u00e9j\u00e0 utilis\u00e9"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(
            MethodArgumentNotValidException exception) {

        var erreur = exception.getBindingResult().getFieldError();

        String message = erreur != null
            ? erreur.getDefaultMessage()
            : "Donnees invalides";

        return ResponseEntity.badRequest()
            .body(Map.of("message", message));
    }
}

