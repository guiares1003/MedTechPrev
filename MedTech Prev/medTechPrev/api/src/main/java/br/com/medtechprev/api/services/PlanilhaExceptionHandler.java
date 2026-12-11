package br.com.medtechprev.api.services;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class PlanilhaExceptionHandler {

    @ExceptionHandler(PlanilhaBloqueadaException.class)
    public ResponseEntity<Object> handlePlanilhaBloqueada(PlanilhaBloqueadaException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("message", ex.getMessage()));
    }
}
