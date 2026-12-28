package com.agendamiento.citas_cardiovascular.cita.dto;

import com.agendamiento.citas_cardiovascular.cita.entity.Genero;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Un texto vacío solo incumple el patrón: así cada campo tiene siempre un único mensaje. */
public record PacienteRequest(
        @NotNull(message = "Escriba el documento.")
        @Pattern(regexp = DOCUMENTO, message = DOCUMENTO_INVALIDO)
        String documento,
        @NotNull(message = "Escriba los nombres.")
        @Pattern(regexp = NOMBRE, message = "Escriba los nombres, solo con letras.")
        String nombres,
        @NotNull(message = "Escriba los apellidos.")
        @Pattern(regexp = NOMBRE, message = "Escriba los apellidos, solo con letras.")
        String apellidos,
        @NotNull(message = "Escriba el teléfono.")
        @Pattern(regexp = TELEFONO, message = TELEFONO_INVALIDO)
        String telefono,
        @NotNull(message = "Escriba el correo.")
        @Pattern(regexp = "\\s*(?=\\S{6,160}\\s*$)[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)*\\.[^\\s@.]{2,}\\s*",
                message = "Escriba un correo válido, como nombre@correo.com.")
        String correo,
        @NotNull(message = "Escriba la edad.")
        @Min(value = 0, message = "Escriba una edad de 0 a 120 años.")
        @Max(value = 120, message = "Escriba una edad de 0 a 120 años.")
        Integer edad,
        @NotNull(message = "Elija el género.") Genero genero,
        @NotNull(message = "Escriba la EPS.")
        @Pattern(regexp = "\\s*\\S.{0,98}\\S\\s*", message = "Escriba la EPS del paciente.")
        String eps) {

    static final String DOCUMENTO = "(?:[A-Za-z0-9][ .-]?){5,15}";
    static final String DOCUMENTO_INVALIDO = "Escriba el documento: de 5 a 15 letras o números.";

    private static final String NOMBRE = "\\s*\\p{L}[\\p{L}\\p{M} .'-]{0,58}[\\p{L}\\p{M}.]\\s*";

    /** Numeración colombiana, con o sin +57 y con espacios o guiones entre números. */
    static final String TELEFONO = "\\s*(?:\\+?57[ -]?)?(?:3(?:[ -]?\\d){9}|6[ -]?0(?:[ -]?\\d){8})\\s*";
    static final String TELEFONO_INVALIDO =
            "Escriba un teléfono de 10 números: celular que empiece por 3 o fijo que empiece por 60.";

    /** No se imprime: son datos personales. */
    @Override
    public String toString() {
        return "PacienteRequest[reservado]";
    }
}
