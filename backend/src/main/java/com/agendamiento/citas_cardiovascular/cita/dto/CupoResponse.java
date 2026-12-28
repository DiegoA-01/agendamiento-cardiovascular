package com.agendamiento.citas_cardiovascular.cita.dto;

import java.time.LocalDateTime;

/** Una hora del turno y si se puede elegir. No incluye datos de quien la ocupa. */
public record CupoResponse(LocalDateTime inicio, LocalDateTime fin, Estado estado) {

    /** {@code SIN_ANTICIPACION}: está libre, pero falta menos del tiempo mínimo o ya pasó. */
    public enum Estado {
        DISPONIBLE,
        OCUPADO,
        SIN_ANTICIPACION
    }
}
