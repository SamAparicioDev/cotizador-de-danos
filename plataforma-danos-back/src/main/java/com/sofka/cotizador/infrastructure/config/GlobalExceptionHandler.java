package com.sofka.cotizador.infrastructure.config;

import com.sofka.cotizador.domain.exception.CotizacionInvalidaException;
import com.sofka.cotizador.domain.exception.ZoneFactorNoEncontradoException;
import com.sofka.cotizador.infrastructure.exception.AgentNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CatalogoNoDisponibleException;
import com.sofka.cotizador.infrastructure.exception.CotizacionNotFoundException;
import com.sofka.cotizador.infrastructure.exception.CotizacionVersionConflictException;
import com.sofka.cotizador.infrastructure.exception.FireTariffNotFoundException;
import com.sofka.cotizador.infrastructure.exception.ServiceUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Manejo global de excepciones. Todas las respuestas de error siguen RFC 7807 (Problem Details).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ProblemDetail> handleDomain(
            ResponseStatusException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(ex.getStatusCode());
        pd.setDetail(ex.getReason());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(ex.getStatusCode())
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
        pd.setDetail("La solicitud contiene campos invalidos");
        pd.setProperty("instance", req.getRequestURI());
        pd.setProperty("errors", errors);
        return ResponseEntity.unprocessableEntity()
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setDetail(ex.getMessage());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(CotizacionNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleCotizacionNotFound(
            CotizacionNotFoundException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        pd.setDetail("Cotizacion no encontrada con folio: " + ex.getNumeroFolio());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(AgentNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleAgentNotFound(
            AgentNotFoundException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setDetail("Agente no existe en catalogo");
        pd.setProperty("instance", req.getRequestURI());
        pd.setProperty("agenteId", ex.getAgenteId().toString());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(CotizacionVersionConflictException.class)
    public ResponseEntity<ProblemDetail> handleVersionConflict(
            CotizacionVersionConflictException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setDetail("La cotizacion fue modificada por otro usuario. Recargue e intente de nuevo.");
        pd.setProperty("instance", req.getRequestURI());
        pd.setProperty("versionActual", ex.getVersionActual());
        pd.setProperty("versionRecibida", ex.getVersionRecibida());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ProblemDetail> handleServiceUnavailable(
            ServiceUnavailableException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE);
        pd.setDetail("Servicio externo no disponible. Intente mas tarde.");
        pd.setProperty("instance", req.getRequestURI());
        pd.setProperty("servicio", ex.getServicio());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetail> handleMissingHeader(
            MissingRequestHeaderException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setDetail("Header requerido ausente: " + ex.getHeaderName());
        pd.setProperty("instance", req.getRequestURI());
        pd.setProperty("header", ex.getHeaderName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(CotizacionInvalidaException.class)
    public ResponseEntity<ProblemDetail> handleCotizacionInvalida(
            CotizacionInvalidaException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setDetail(ex.getMessage());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.unprocessableEntity()
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(ZoneFactorNoEncontradoException.class)
    public ResponseEntity<ProblemDetail> handleZoneFactorNoEncontrado(
            ZoneFactorNoEncontradoException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setDetail("Factor de zona no encontrado: " + ex.getMessage());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.unprocessableEntity()
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ProblemDetail> handleIllegalState(
            IllegalStateException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setDetail(ex.getMessage());
        pd.setProperty("instance", req.getRequestURI());
        return ResponseEntity.unprocessableEntity()
                .contentType(MediaType.valueOf("application/problem+json"))
                .body(pd);
    }
}
