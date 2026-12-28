package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

/** Paciente que el médico agenda en una hora libre. El médico sale del token. */
public record AgendarPacienteRequest(
        @NotNull(message = "Elija una hora.") LocalDateTime inicio,
        @NotNull(message = "Escriba los datos del paciente.") @Valid PacienteRequest paciente,
        @NotNull(message = "Escriba el motivo de la consulta.")
        @Pattern(regexp = ProgramarCitaRequest.MOTIVO, message = ProgramarCitaRequest.MOTIVO_INVALIDO)
        String motivo) {

    /** El motivo es un dato de salud: no se imprime. */
    @Override
    public String toString() {
        return "AgendarPacienteRequest[inicio=" + inicio + "]";
    }
}
