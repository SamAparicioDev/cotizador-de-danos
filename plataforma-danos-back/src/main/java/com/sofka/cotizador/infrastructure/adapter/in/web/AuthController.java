package com.sofka.cotizador.infrastructure.adapter.in.web;

import com.sofka.cotizador.domain.port.in.LoginCommand;
import com.sofka.cotizador.domain.port.in.LoginResult;
import com.sofka.cotizador.domain.port.in.LoginUseCase;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.LoginRequest;
import com.sofka.cotizador.infrastructure.adapter.in.web.dto.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada REST para autenticacion.
 * Unico endpoint publico del sistema segun RN-05.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;

    /**
     * POST /api/v1/auth/login
     * Autentica al usuario y retorna JWT + rol + expiracion.
     * Publico — no requiere Authorization header.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResult result = loginUseCase.execute(
                new LoginCommand(request.email(), request.password())
        );
        return ResponseEntity.ok(
                new LoginResponse(result.token(), result.role(), result.expiresAt())
        );
    }
}
