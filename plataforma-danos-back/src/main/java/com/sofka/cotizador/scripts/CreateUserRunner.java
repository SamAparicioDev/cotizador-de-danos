package com.sofka.cotizador.scripts;

import com.sofka.cotizador.domain.model.User;
import com.sofka.cotizador.domain.model.vo.Role;
import com.sofka.cotizador.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("create-user")
public class CreateUserRunner implements CommandLineRunner {

    private final UserRepositoryPort userRepository;
    private final BCryptPasswordEncoder encoder;

    private static final Set<String> VALID_ROLES = Set.of("EJECUTIVO_CUENTA", "ADMINISTRADOR");

    @Override
    public void run(String... args) {
        if (args.length < 3) {
            System.err.println("Uso: CreateUserRunner <email> <password> <role>");
            System.err.println("Roles validos: EJECUTIVO_CUENTA, ADMINISTRADOR");
            return;
        }

        String email = args[0];
        String password = args[1];
        String role = args[2];

        if (!VALID_ROLES.contains(role)) {
            throw new IllegalArgumentException(
                    "Rol invalido: '" + role + "'. Roles validos: " + VALID_ROLES);
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException("Email ya registrado: " + email);
        }

        User user = new User(
                UUID.randomUUID(),
                email,
                encoder.encode(password),
                Role.valueOf(role),
                true,
                Instant.now()
        );

        userRepository.save(user);
        System.out.println("Usuario creado exitosamente: " + email);
        log.info("Usuario creado: email={}, role={}", email, role);
    }
}
