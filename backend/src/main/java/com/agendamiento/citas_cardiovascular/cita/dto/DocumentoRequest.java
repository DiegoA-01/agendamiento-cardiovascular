package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Documento con el que el invitado consulta o cancela. Va en el cuerpo y no en la dirección. */
public record DocumentoRequest(
        @NotNull(message = PacienteRequest.DOCUMENTO_INVALIDO)
        @Pattern(regexp = PacienteRequest.DOCUMENTO, message = PacienteRequest.DOCUMENTO_INVALIDO)
        String documento) {

    /** No se imprime: es un dato personal. */
    @Override
    public String toString() {
        return "DocumentoRequest[reservado]";
    }
}
