package com.agendamiento.citas_cardiovascular.cita.entity;

/** Estado de una cita. Todos ocupan la hora, excepto {@link #CANCELADA} (RN-03). */
public enum EstadoCita {
    PROGRAMADA,
    CANCELADA
}
