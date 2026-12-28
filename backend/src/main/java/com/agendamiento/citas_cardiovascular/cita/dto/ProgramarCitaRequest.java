package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

/** Sin duración ni hora final: las fija el sistema (RN-04). */
public record ProgramarCitaRequest(
        @NotNull(message = "Elija un médico.") Long medicoId,
        @NotNull(message = "Elija una hora.") LocalDateTime inicio,
        @NotNull(message = "Escriba los datos del paciente.") @Valid PacienteRequest paciente,
        @NotNull(message = "Escriba el motivo de la consulta.")
        @Pattern(regexp = MOTIVO, message = MOTIVO_INVALIDO)
        String motivo) {

    static final String MOTIVO = "(?s)\\s*\\S.{3,498}\\S\\s*";
    static final String MOTIVO_INVALIDO = "Escriba el motivo de la consulta: de 5 a 500 letras.";

    /** El motivo es un dato de salud: no se imprime. */
    @Override
    public String toString() {
        return "ProgramarCitaRequest[medicoId=" + medicoId + ", inicio=" + inicio + "]";
    }
}
