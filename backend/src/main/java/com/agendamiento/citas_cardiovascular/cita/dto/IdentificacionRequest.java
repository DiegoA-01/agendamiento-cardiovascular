package com.agendamiento.citas_cardiovascular.cita.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Con qué se identifica el invitado para consultar o cancelar: su documento y el teléfono que dio al agendar.
 *
 * <p>El teléfono evita que alguien que solo conoce el documento vea o cancele citas ajenas.
 */
public record IdentificacionRequest(
        @NotNull(message = PacienteRequest.DOCUMENTO_INVALIDO)
        @Pattern(regexp = PacienteRequest.DOCUMENTO, message = PacienteRequest.DOCUMENTO_INVALIDO)
        String documento,
        @NotNull(message = PacienteRequest.TELEFONO_INVALIDO)
        @Pattern(regexp = PacienteRequest.TELEFONO, message = PacienteRequest.TELEFONO_INVALIDO)
        String telefono) {

    /** No se imprime: son datos personales. */
    @Override
    public String toString() {
        return "IdentificacionRequest[reservado]";
    }
}
