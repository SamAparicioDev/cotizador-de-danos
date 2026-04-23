package com.sofka.coreOhs.infrastructure.config;

import com.sofka.coreOhs.domain.agent.exception.AgentNoEncontradoException;
import com.sofka.coreOhs.domain.agent.exception.AgentYaExisteException;
import com.sofka.coreOhs.domain.firetariff.exception.FireTariffNoEncontradaException;
import com.sofka.coreOhs.domain.zipcode.exception.ZipCodeNoEncontradoException;
import com.sofka.coreOhs.domain.zonefactor.exception.ZoneFactorNoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Manejo global de errores en formato RFC 7807 (application/problem+json).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AgentYaExisteException.class)
    public ResponseEntity<ProblemDetail> handleAgentYaExiste(
            AgentYaExisteException ex, HttpServletRequest req) {
        log.warn("Conflicto de agente: {}", ex.getMessage());
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Conflicto");
        pd.setDetail(ex.getMessage());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler({
            AgentNoEncontradoException.class,
            ZipCodeNoEncontradoException.class,
            FireTariffNoEncontradaException.class,
            ZoneFactorNoEncontradoException.class
    })
    public ResponseEntity<ProblemDetail> handleNotFound(
            RuntimeException ex, HttpServletRequest req) {
        log.warn("Recurso no encontrado: {}", ex.getMessage());
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        pd.setTitle("No encontrado");
        pd.setDetail(ex.getMessage());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest req) {
        log.warn("Argumento invalido: {}", ex.getMessage());
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setTitle("Entidad no procesable");
        pd.setDetail(ex.getMessage());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> Map.of("field", e.getField(), "message", e.getDefaultMessage()))
                .toList();
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setTitle("Errores de validacion");
        pd.setDetail("La solicitud contiene campos invalidos");
        pd.setProperty("instance", req.getRequestURI());
        pd.setProperty("errors", errors);
        return ResponseEntity.unprocessableEntity()
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }
}
