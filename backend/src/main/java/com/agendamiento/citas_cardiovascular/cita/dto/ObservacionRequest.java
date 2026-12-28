package com.agendamiento.citas_cardiovascular.cita.dto;

import com.agendamiento.citas_cardiovascular.cita.entity.Novedad;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Observación del médico.
 *
 * @param novedad por qué no se atendió la cita, o nulo si solo se deja la observación
 */
public record ObservacionRequest(
        Novedad novedad,
        @NotNull(message = "Escriba la observación.")
        @Pattern(regexp = "(?s)\\s*\\S.{1,498}\\S\\s*", message = "Escriba la observación: de 3 a 500 letras.")
        String observacion) {

    /** Puede tener datos de salud: no se imprime. */
    @Override
    public String toString() {
        return "ObservacionRequest[novedad=" + novedad + "]";
    }
}
