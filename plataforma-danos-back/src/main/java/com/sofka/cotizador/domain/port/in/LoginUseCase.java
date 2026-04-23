package com.sofka.cotizador.domain.port.in;

/**
 * Puerto de entrada: caso de uso de autenticacion.
 * La implementacion vive en domain/service/LoginService.java.
 */
public interface LoginUseCase {

    /**
     * Autentica al usuario con las credenciales proporcionadas.
     *
     * @param command credenciales del usuario (email + password en texto plano)
     * @return resultado con JWT, rol y expiracion
     * @throws org.springframework.web.server.ResponseStatusException HTTP 401 si credenciales invalidas
     * @throws org.springframework.web.server.ResponseStatusException HTTP 403 si usuario inactivo
     */
    LoginResult execute(LoginCommand command);
}
