package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Sin duración ni hora final: las fija el sistema (RN-04). */
public record ProgramarCitaRequest(
        @NotNull(message = "Elija un médico.") Long medicoId,
        @NotNull(message = "Elija una hora.") LocalDateTime inicio,
        @NotNull(message = "Escriba los datos del paciente.") @Valid PacienteRequest paciente) {
}
