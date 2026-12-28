package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.constraints.NotBlank;

public record IdentificarCitaRequest(
        @NotBlank(message = "Escriba el documento.") String documento,
        @NotBlank(message = "Escriba el código de la cita.") String codigo) {
}
