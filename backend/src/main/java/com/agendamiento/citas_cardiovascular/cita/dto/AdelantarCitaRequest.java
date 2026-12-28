package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Nueva hora de inicio de una cita que se adelanta. */
public record AdelantarCitaRequest(@NotNull(message = "Elija una hora.") LocalDateTime inicio) {
}
