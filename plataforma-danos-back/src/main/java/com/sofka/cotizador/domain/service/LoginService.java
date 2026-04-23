package com.sofka.cotizador.domain.service;

import com.sofka.cotizador.domain.model.User;
import com.sofka.cotizador.domain.port.in.LoginCommand;
import com.sofka.cotizador.domain.port.in.LoginResult;
import com.sofka.cotizador.domain.port.in.LoginUseCase;
import com.sofka.cotizador.domain.port.out.UserRepositoryPort;
import com.sofka.cotizador.infrastructure.config.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Implementacion del caso de uso de login.
 * Valida credenciales con BCrypt, verifica estado del usuario y genera JWT.
 * Reglas de negocio aplicadas:
 *   - RN-04: contraseña validada con BCrypt
 *   - RN-01: solo roles EJECUTIVO_CUENTA y ADMINISTRADOR
 *   - CRITERIO-1.2: credenciales invalidas → HTTP 401
 *   - CRITERIO-1.3: usuario inactivo → HTTP 403
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoginService implements LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public LoginResult execute(LoginCommand command) {
        User user = userRepository.findByEmail(command.email())
                .orElseThrow(() -> {
                    log.info("Intento de login con email no registrado: {}", command.email());
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
                });

        if (!user.isActive()) {
            log.info("Intento de login de usuario inactivo: {}", command.email());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Usuario inactivo. Contacte al administrador.");
        }

        if (!passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            log.info("Contrasena incorrecta para usuario: {}", command.email());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        log.info("Login exitoso para usuario: {} con rol: {}", user.getEmail(), user.getRole());

        return new LoginResult(token, user.getRole().name(), jwtService.getExpiresAt());
    }
}
