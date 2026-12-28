package com.agendamiento.citas_cardiovascular.cita.dto;

import java.time.LocalDateTime;

public record CupoResponse(LocalDateTime inicio, LocalDateTime fin, Estado estado) {

    public enum Estado {
        DISPONIBLE,
        OCUPADO,
        SIN_ANTICIPACION
    }
}
