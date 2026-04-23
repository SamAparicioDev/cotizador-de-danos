package com.sofka.cotizador.domain.port.in;

/**
 * Comando de entrada para el caso de uso de login.
 * Encapsula las credenciales del usuario de forma inmutable.
 */
public record LoginCommand(String email, String password) {

    public LoginCommand {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("El email es obligatorio");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("La contrasena es obligatoria");
    }
}
