package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.constraints.NotBlank;

/** Las dos llaves con las que un invitado demuestra que la cita es suya. */
public record IdentificarCitaRequest(
        @NotBlank(message = "Escriba el documento.") String documento,
        @NotBlank(message = "Escriba el código de la cita.") String codigo) {
}
