package com.agendamiento.citas_cardiovascular.autenticacion.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Configuración del token. La aplicación no arranca si el secreto falta o es corto. */
@Validated
@ConfigurationProperties("app.jwt")
public record JwtPropiedades(
        @NotNull @Size(min = 32, message = "JWT_SECRETO debe tener al menos 32 caracteres") String secreto,
        @NotNull Duration duracion) {

    /** El valor no se imprime: es un secreto. */
    @Override
    public String toString() {
        return "JwtPropiedades[duracion=" + duracion + "]";
    }
}
