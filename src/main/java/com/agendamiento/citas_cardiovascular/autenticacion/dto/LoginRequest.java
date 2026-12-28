package com.agendamiento.citas_cardiovascular.autenticacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Escriba el correo.") String correo,
        @NotBlank(message = "Escriba la contraseña.") @Size(max = 72, message = "La contraseña es demasiado larga.")
        String clave) {

    /** La clave no se imprime. */
    @Override
    public String toString() {
        return "LoginRequest[correo=" + correo + "]";
    }
}
